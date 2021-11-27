package net.hypixel.npc;

import com.mojang.authlib.properties.Property;
import com.mojang.util.UUIDTypeAdapter;
import lombok.AllArgsConstructor;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.UUID;

@AllArgsConstructor
public class Skin {
    public static final Skin DEFAULT = new Skin("eyJ0aW1lc3RhbXAiOjE0MzQ2MjAwMjczOTcsInByb2ZpbGVJZCI6ImU0MDE1NTBiZjNkNzRlMThiMzYxNWQzNDNjNTliMjA3IiwicHJvZmlsZU5hbWUiOiJaZWFsb2NrIiwiaXNQdWJsaWMiOnRydWUsInRleHR1cmVzIjp7IlNLSU4iOnsidXJsIjoiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9jMTYxNGMyN2NhYTRkYTJlNzhkZTBkNThjMTM0YTUzZGVjZTQ0Mjk5YzZkYTgyMmY4OTI4YTMyZDNlYmI0OCIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
            "h+R5ILhbCgqqSZWtq53ovhNN1cuEIwoMLysbXr2HOvMyu25/BTDBukzBaAJIASLHhrCvD9R3FN4kLNY5E35G2rSPvIWOZmMq26ExD+A9CQ/eujfgpgpuFjpxW3bg3dGML0QrhoXpCT3VbQhFbSTfjn8LtKIdxhK/iET72v1exETFzz5hETnBc+x3C+ahIOvA4ZaL8wzOCQOd97eLoVJu8GuwF58SL0WVm94kK7U3Nq+52IHV5mUeC+GnN5A2JSWxQ8IG7kSBI8lgnQ3LVtLNrljwEWTkHLDl6VNlAef5anDaPWbpBW1ixTH4j2xtRIfzoXHsf1Jktg6/G5KkYzmBRN1ip1aP4ry9Ei+6YbQOg0Tuv1AjonfYUiROoGwcHbtLGjJLrkQw9n9L7PZ2/5Njh4urgF5NzNwRW7Bp9p4TaN51AN8arUewRs1+mh0Q/O8xByXM+0eDsznb/D7ml5YVm54drmPACoPHJ1Tl9AFiUwwH9wxfGoMSL5ja5wvU+HK1HX51vwPqxLxdKdQdoZXdNWapuhxV/N5iyOx4t1u59GoC2eSNbKFZuDECaBuJB6TxDqUs1izBi1xR8kqUDTsTHduFl/pdERfwuDOnrb6lZkcSN02841iPkiYYjArY8gjs2T+AdGmoybNC9mOEs2o+uaUK6cjM3G+Olvw9BYgxhJ0=");


    public String textures;
    public String signature;

    public static Skin fromUUID(UUID id) {
        try {
            HttpsURLConnection connection = (HttpsURLConnection) new URL(String.format("https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false", UUIDTypeAdapter.fromUUID(id))).openConnection();

            if (connection.getResponseCode() == HttpsURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder reply = new StringBuilder();
                while (reader.ready()) {
                    reply.append(reader.readLine());
                    reply.append("\n");
                }
                reader.close();
                String skin = reply.toString().split("\"value\" : \"")[1].split("\"")[0];
                String signature = reply.toString().split("\"signature\" : \"")[1].split("\"")[0];

                return new Skin(skin, signature);
            } else {
                System.out.println("Connection could not be opened (Response code " + connection.getResponseCode() + ", " + connection.getResponseMessage() + ")");
                return null;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
