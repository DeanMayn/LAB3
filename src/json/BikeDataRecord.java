package json;

import java.util.Iterator;

import org.json.JSONArray;

/**
 * Represents a single GPS track point record from the cycling dataset.
 * Each record holds sensor data captured approximately once per second.
 *
 * Field order in the raw JSON array:
 *   [0]  timestamp  – Garmin epoch; add 631065600 to get Unix UTC
 *   [1]  distance   – meters from start of ride
 *   [2]  heartrate  – bpm
 *   [3]  speed      – m/s
 *   [4]  altitude   – meters
 *   [5]  latitude   – decimal degrees
 *   [6]  longitude  – decimal degrees
 *   [7]  power      – watts
 *   [8]  cadence    – rpm
 *   [9]  temperature– °C
 *   [10] radarArray – nested array of [distance_behind_m, approach_speed_m/s] per vehicle
 */
public class BikeDataRecord implements Comparable<BikeDataRecord> {

    private long  timestamp;
    private float distance;
    private int   heartrate;
    private float speed;      // m/s
    private float alt;        // meters
    private float lat;        // decimal degrees
    private float lng;        // decimal degrees
    private int   pow;        // watts
    private int   cad;        // rpm
    private float degC;       // °C
    private int[][] radarArray = null;

    /**
     * Controls which field compareTo() sorts by.
     *   0 = timestamp, 1 = distance, 2 = heartrate, 3 = speed,
     *   4 = altitude,  5 = latitude, 6 = longitude, 7 = power,
     *   8 = cadence,   9 = temperature
     */
    public static int sortCriteria = 1;

    /**
     * Parses one JSON array record into a BikeDataRecord.
     *
     * @param recjson  the raw JSONArray for this record (indices 0–10)
     */
    public BikeDataRecord(JSONArray recjson) {
        timestamp = Long.parseLong(recjson.getString(0));
        distance  = Float.parseFloat(recjson.getString(1));
        heartrate = Integer.parseInt(recjson.getString(2));
        speed     = Float.parseFloat(recjson.getString(3));
        alt       = Float.parseFloat(recjson.getString(4));
        lat       = Float.parseFloat(recjson.getString(5));
        lng       = Float.parseFloat(recjson.getString(6));
        pow       = Integer.parseInt(recjson.getString(7));
        cad       = Integer.parseInt(recjson.getString(8));
        degC      = Float.parseFloat(recjson.getString(9));

        // Parse the radar vehicle array (may be empty when no cars are detected)
        JSONArray jsonRadarArray = recjson.getJSONArray(10);
        if (jsonRadarArray.length() > 0) {
            radarArray = new int[jsonRadarArray.length()][2];
            Iterator<Object> it = jsonRadarArray.iterator();
            int ri = 0;
            while (it.hasNext()) {
                JSONArray vehData = (JSONArray) it.next();
                radarArray[ri][0] = vehData.getInt(0); // range behind (m)
                if (vehData.length() > 1) {
                    radarArray[ri][1] = vehData.getInt(1); // approach speed (m/s)
                }
                ri++;
            }
        }
    }

    // ---------------------------------------------------------------
    //  Comparable – used by MergeSort in BikeAnalyzer
    // ---------------------------------------------------------------
    @Override
    public int compareTo(BikeDataRecord o) {
        switch (sortCriteria) {
            case 0:  return Long.compare(timestamp, o.timestamp);
            case 1:  return Float.compare(distance, o.distance);
            case 2:  return Integer.compare(heartrate, o.heartrate);
            case 3:  return Float.compare(speed, o.speed);
            case 4:  return Float.compare(alt, o.alt);
            case 5:  return Float.compare(lat, o.lat);
            case 6:  return Float.compare(lng, o.lng);
            case 7:  return Integer.compare(pow, o.pow);
            case 8:  return Integer.compare(cad, o.cad);
            case 9:  return Float.compare(degC, o.degC);
            default: return Float.compare(alt, o.alt);
        }
    }

    @Override
    public String toString() {
        return String.format(
            "BikeDataRecord [ts=%d, dist=%.1fm, hr=%dbpm, spd=%.2fm/s, alt=%.1fm, " +
            "lat=%.5f, lng=%.5f, pow=%dW, cad=%drpm, temp=%.1f°C]",
            timestamp, distance, heartrate, speed, alt, lat, lng, pow, cad, degC);
    }

    // ---------------------------------------------------------------
    //  Getters
    // ---------------------------------------------------------------
    public long    getTimestamp()  { return timestamp; }
    public float   getDistance()   { return distance;  }
    public int     getHeartrate()  { return heartrate; }
    public float   getSpeed()      { return speed;     }
    public float   getAlt()        { return alt;       }
    public float   getLat()        { return lat;       }
    public float   getLng()        { return lng;       }
    public int     getPow()        { return pow;       }
    public int     getCad()        { return cad;       }
    public float   getDegC()       { return degC;      }
    public int[][] getRadarArray() { return radarArray;}
}
