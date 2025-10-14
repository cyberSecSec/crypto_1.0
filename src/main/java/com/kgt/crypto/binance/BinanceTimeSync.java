package com.kgt.crypto.binance;

import com.binance.connector.client.SpotClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;

@Slf4j
@RequiredArgsConstructor
public class BinanceTimeSync {

    private final SpotClient client;
    private volatile long timeOffsetMillis = 0L;

    /**
     * Synchronizes local time with Binance server time.
     * Fetches server time and calculates the offset between local and server time.
     */
    public void syncServerTime() {
        try {
            long localTimeBefore = System.currentTimeMillis();
            String response = client.createMarket().time();
            long localTimeAfter = System.currentTimeMillis();

            JSONObject json = new JSONObject(response);
            long serverTime = json.getLong("serverTime");

            // Calculate offset: use average of before/after to account for network latency
            long localTimeAvg = (localTimeBefore + localTimeAfter) / 2;
            timeOffsetMillis = serverTime - localTimeAvg;

            log.info("Time synchronized with Binance server. Offset: {} ms", timeOffsetMillis);
        } catch (Exception e) {
            log.error("Failed to synchronize time with Binance server", e);
            // Keep existing offset or 0 if this is the first sync
        }
    }

    /**
     * Returns the current timestamp adjusted by the server time offset.
     * This should be used for all signed Binance API requests.
     *
     * @return Corrected timestamp in milliseconds
     */
    public long getCorrectedTimestamp() {
        return System.currentTimeMillis() + timeOffsetMillis;
    }
}
