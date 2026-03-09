package com.elysium;

import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class Main {
    private static final HttpClient httpClient = HttpClient.newHttpClient();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("Enter a player name (or type 'exit' to quit): ");
            String name = scanner.nextLine().trim();

            if (name.equalsIgnoreCase("exit")) {
                System.out.println("Exiting...");
                break;
            }

            processPlayer(name);
        }
    }

    private static void processPlayer(String name) {
        try {
            HttpRequest request = HttpRequest.newBuilder(new URI(
                            "https://mctiers.com/api/v2/profile/by-name/" + name))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200 || response.body().contains("Player not found")) {
                System.out.println("Player '" + name + "' not found.\n");
                return;
            }

            JSONObject json = new JSONObject(response.body());

            printPlayerInfo(json);

            if (!json.has("rankings") || json.getJSONObject("rankings").isEmpty()) {
                System.out.println("Player '" + name + "' isn't tested in any gamemode.\n");
                return;
            }

            printRankings(json.getJSONObject("rankings"));

        } catch (URISyntaxException | IOException | InterruptedException e) {
            System.err.println("Error fetching player " + name + ": " + e.getMessage());
        }
    }

    private static void printPlayerInfo(JSONObject json) {
        String playerName = json.optString("name", "Unknown");
        String playerRegion = json.optString("region", "Unknown");
        String UUID = json.optString("uuid", "Unknown");
        int points = json.optInt("points", 0);
        int overall = json.optInt("overall", 0);
        long discordID = json.optLong("discord_id", 0);

        System.out.println("==========================================");
        System.out.println("Player Name: " + playerName);
        System.out.println("Player Region: " + playerRegion);
        System.out.println("Points: " + points);
        System.out.println("Overall: " + overall);
        System.out.println("Discord: " + discordID);
        System.out.println("UUID: " + UUID);
    }

    private static void printRankings(JSONObject rankings) {
        for (String gamemode : rankings.keySet()) {
            JSONObject mode = rankings.getJSONObject(gamemode);

            int tier = mode.optInt("tier", 0);
            int pos = mode.optInt("pos", 0);
            String tierPos = (pos == 1) ? "LT" : "HT";

            int peakTier = mode.optInt("peak_tier", 0);
            int peakPos = mode.optInt("peak_pos", 0);
            String peakTierPos = (peakPos == 1) ? "LT" : "HT";

            boolean retired = mode.optBoolean("retired", false);

            System.out.print("Gamemode: " + gamemode);
            System.out.print(" | Tier: " + tierPos + tier);
            System.out.print(" | Peak Tier: " + peakTierPos + peakTier);
            if (retired) {
                System.out.print(" | Retired");
            }
            System.out.println();
        }
        System.out.println("==========================================\n");
    }
}