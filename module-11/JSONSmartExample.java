/*
 * William Judd II
 * 12/20/2026
 * CSD-420 Module 11.2
 *
 * Additional researched example based on json-smart's
 * TestTaillingJunk.java, Example 2, reproduced in the reference below:
 * https://www.javatips.net/api/net.minidev.json.parser.jsonparser
 *
 * The original tests check how the parser handles trailing whitespace.
 * Adapted into a standalone program with an explicit depth limit and
 * output showing both accepted and rejected input.
 */

import net.minidev.json.JSONObject;
import net.minidev.json.parser.JSONParser;
import net.minidev.json.parser.ParseException;

public class JSONSmartExample {

    public static void main(String[] args) throws ParseException {
        // Use strict parsing while allowing trailing whitespace.
        int mode = JSONParser.MODE_STRICTEST
                | JSONParser.ACCEPT_TAILLING_SPACE
                | JSONParser.LIMIT_JSON_DEPTH;
        JSONParser parser = new JSONParser(mode);

        // Whitespace after a valid JSON object is permitted.
        String s = "{\"t\":0}   ";
        JSONObject object = (JSONObject) parser.parse(s);

        System.out.println("Accepted JSON: " + object.toJSONString());
        System.out.println("Value of t: " + object.get("t"));

        // Unexpected text after a JSON object should be rejected.
        try {
            parser.parse("{\"t\":0} extra");
            System.out.println("Unexpected result: invalid JSON accepted.");
        } catch (ParseException e) {
            System.out.println("Invalid JSON rejected.");
        }
    }
}
