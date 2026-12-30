const express = require('express');
const axios = require('axios');
const cors = require('cors');
const NodeCache = require('node-cache');

const app = express();
const port = 3000;

// Cache for 1 hour (3600 seconds)
const predictionCache = new NodeCache({ stdTTL: 3600 });
const USER_DAILY_LIMIT = 5;

app.use(cors());
app.use(express.json());

// Mock Database for User Status (In production, use a real DB)
const users = {
    'user_free': { type: 'FREE', daily_views: 0, last_reset: Date.now() },
    'user_vip': { type: 'VIP', daily_views: 0, last_reset: Date.now() }
};

// Middleware to simulate authentication
const authenticateUser = (req, res, next) => {
    const userId = req.headers['user-id'] || 'user_free';
    if (!users[userId]) {
        users[userId] = { type: 'FREE', daily_views: 0, last_reset: Date.now() };
    }
    req.user = users[userId];
    req.userId = userId;
    next();
};

// Helper: Reset daily limits if needed
const checkDailyReset = (user) => {
    const now = Date.now();
    const oneDay = 24 * 60 * 60 * 1000;
    if (now - user.last_reset > oneDay) {
        user.daily_views = 0;
        user.last_reset = now;
    }
};

// Mock Metryx API Response
const fetchFromMetryx = async (date) => {
    // In a real app, call the actual API:
    // return axios.get(`https://api.metryx.pro/predictions?date=${date}&key=${process.env.METRYX_API_KEY}`);
    
    // Returning Mock Data for demonstration
    return [
        {
            match_id: 101,
            league: "Premier League",
            home_team: "Man Utd",
            away_team: "Liverpool",
            date: new Date().toISOString(),
            predicted_score: "2-1",
            predicted_odds: { home_win: 1.85, draw: 3.40, away_win: 4.20 },
            over_under_2_5: "Over",
            btts: "Yes",
            risk_level: "Medium",
            vip_only: true // High value predictions are VIP
        },
        {
            match_id: 102,
            league: "La Liga",
            home_team: "Real Madrid",
            away_team: "Barcelona",
            date: new Date().toISOString(),
            predicted_score: "1-1",
            predicted_odds: { home_win: 2.10, draw: 3.20, away_win: 3.10 },
            over_under_2_5: "Under",
            btts: "Yes",
            risk_level: "High",
            vip_only: true
        },
        {
            match_id: 103,
            league: "Bundesliga",
            home_team: "Bayern",
            away_team: "Dortmund",
            date: new Date().toISOString(),
            predicted_score: "3-1",
            predicted_odds: { home_win: 1.50, draw: 4.50, away_win: 5.50 },
            over_under_2_5: "Over",
            btts: "Yes",
            risk_level: "Low",
            vip_only: false // Standard prediction
        }
    ];
};

app.get('/api/predictions', authenticateUser, async (req, res) => {
    try {
        const { date } = req.query; // Format: YYYY-MM-DD
        const cacheKey = `predictions_${date}`;
        
        // 1. Check Cache
        let predictions = predictionCache.get(cacheKey);
        if (!predictions) {
            console.log("Cache miss. Fetching from Metryx...");
            predictions = await fetchFromMetryx(date);
            predictionCache.set(cacheKey, predictions);
        }

        // 2. Apply VIP/Free Logic
        checkDailyReset(req.user);
        
        const responseData = predictions.map(match => {
            // Logic: Is this specific match locked for this user?
            let isLocked = false;

            if (req.user.type === 'FREE') {
                // If it's marked VIP-only by the system, it's locked
                if (match.vip_only) {
                    isLocked = true;
                }
                // Also check daily limit? 
                // Creating a simplified view for locked content
            }

            // Return filtered view
            if (isLocked) {
                return {
                    match_id: match.match_id,
                    league: match.league,
                    home_team: match.home_team,
                    away_team: match.away_team,
                    date: match.date,
                    // Obscure data for locked matches
                    predicted_score: "???", 
                    predicted_odds: null,
                    over_under_2_5: "???",
                    btts: "???",
                    risk_level: match.risk_level, // Show risk to entice
                    vip_only: true, // Frontend uses this to show Lock icon
                    is_locked: true
                };
            } else {
                return {
                    ...match,
                    is_locked: false
                };
            }
        });

        res.json({
            user_status: req.user.type,
            remaining_daily_free: Math.max(0, USER_DAILY_LIMIT - req.user.daily_views),
            predictions: responseData
        });

    } catch (error) {
        console.error(error);
        res.status(500).json({ error: "Internal Server Error" });
    }
});

// Endpoint to unlock a specific match via Rewarded Ad
app.post('/api/unlock', authenticateUser, (req, res) => {
    const { match_id } = req.body;
    // Logic: Verify ad was watched (e.g., validate server-side token from Ad SDK)
    // For now, we assume success
    
    // In a real app, we would store this unlock in a temporary separate cache 
    // or return the specific match data immediately.
    
    // For this mock, we just return the full data for that match ID
    const date = new Date().toISOString().split('T')[0]; // Simplify date handling
    // We'd fetch distinct match here. 
    // Mock response:
    res.json({
        success: true,
        match_data: {
             match_id: match_id,
             // ... populate with real data from cache
             predicted_score: "2-1", // Example
             is_locked: false
        }
    });
});

app.listen(port, () => {
    console.log(`Matchly Backend running on port ${port}`);
});
