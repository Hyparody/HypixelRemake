package net.hypixel.network.master.database.impl;

import com.mongodb.BasicDBObject;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import net.hypixel.goliath.GoliathAccount;
import net.hypixel.network.master.database.HypixelDatabase;
import net.hypixel.util.Pair;
import net.ultragrav.serializer.JsonMeta;
import org.bson.BsonBinarySubType;
import org.bson.Document;
import org.bson.UuidRepresentation;
import org.bson.codecs.UuidCodecProvider;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.types.Binary;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HypMongo extends HypixelDatabase {
    private static final UpdateOptions UPSERT = new UpdateOptions().upsert(true);

    MongoClient mongoClient;
    public MongoCollection<Document> playerData;
    public MongoCollection<Document> goliathAccounts;
    private MongoCredential credential;

    public HypMongo(MongoCredential credential) {
        this.credential = credential;
    }

    @Override
    public void init(String remote, int port) {
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString("mongodb://" + remote + ":" + port))
                .credential(credential)
                .build();
        mongoClient = MongoClients.create(settings);
        playerData = mongoClient.getDatabase("hyparody").getCollection("player_data")
                .withCodecRegistry(codecRegistries());
        goliathAccounts = mongoClient.getDatabase("hyparody").getCollection("goliath_accounts")
                .withCodecRegistry(codecRegistries());
    }

    @Override
    public JsonMeta getPlayerData(UUID player) {
        return docToJsonMeta(playerData.find(new BasicDBObject("_id", player)).first());
    }

    @Override
    public void upsertPlayerData(UUID player, JsonMeta meta) {
        playerData.updateOne(
                new BasicDBObject("_id", player),
                new Document("$set",
                        jsonMetaToDocument(meta).append("_id", player)
                ),
                UPSERT
        );
    }

    @Override
    public List<Pair<UUID, String>> searchPlayers(String name) {
        FindIterable<Document> it = playerData.find(
                new Document()
                        .append("playername", new Document("$regex", "").append("$options", "i"))
        ).limit(100).projection(new Document("playername", 1));

        List<Pair<UUID, String>> ret = new ArrayList<>(100);
        for (Document doc : it) {
            ret.add(new Pair<>(doc.get("_id", UUID.class), doc.getString("name")));
        }
        return ret;
    }

    private Document jsonMetaToDocument(JsonMeta meta) {
        if (meta == null) return null;
        return new Document(meta.asFlatMap());
    }

    private JsonMeta docToJsonMeta(Document doc) {
        if (doc == null) return null;
        JsonMeta ret = new JsonMeta();
        for (Map.Entry<String, Object> ent : doc.entrySet()) {
            if (ent.getValue() instanceof Document) {
                ret.set(ent.getKey(), docToJsonMeta((Document) ent.getValue()));
            } else if (ent.getValue() instanceof Binary) {
                Binary bin = ((Binary) ent.getValue());

                if (bin.getType() == BsonBinarySubType.UUID_STANDARD.getValue()) {
                    byte[] bytes = bin.getData();
                    long x1 = 0L;
                    x1 |= 255L & (long)bytes[7];
                    x1 |= (255L & (long)bytes[6]) << 8;
                    x1 |= (255L & (long)bytes[5]) << 16;
                    x1 |= (255L & (long)bytes[4]) << 24;
                    x1 |= (255L & (long)bytes[3]) << 32;
                    x1 |= (255L & (long)bytes[2]) << 40;
                    x1 |= (255L & (long)bytes[1]) << 48;
                    x1 |= (255L & (long)bytes[0]) << 56;
                    long x2 = 0L;
                    x2 |= 255L & (long)bytes[15];
                    x2 |= (255L & (long)bytes[14]) << 8;
                    x2 |= (255L & (long)bytes[13]) << 16;
                    x2 |= (255L & (long)bytes[12]) << 24;
                    x2 |= (255L & (long)bytes[11]) << 32;
                    x2 |= (255L & (long)bytes[10]) << 40;
                    x2 |= (255L & (long)bytes[9]) << 48;
                    x2 |= (255L & (long)bytes[8]) << 56;
                    ret.set(ent.getKey(), new UUID(x1, x2));
                } else {
                    ret.set(ent.getKey(), bin.getData());
                }
            } else {
                ret.set(ent.getKey(), ent.getValue());
            }
        }
        return ret;
    }

    //Goliath


    @Override
    public void upsertGoliathAccount(GoliathAccount account) {
        JsonMeta meta = account.serialize();
        UUID accountId = account.getId();
        goliathAccounts.updateOne(
                new BasicDBObject("_id", accountId),
                new Document("$set", jsonMetaToDocument(meta).append("_id", accountId)),
                UPSERT
        );
    }

    @Override
    public List<GoliathAccount> getGoliathAccounts() {
        List<GoliathAccount> accountList = new ArrayList<>();
        for (Document doc : goliathAccounts.find()) {
            JsonMeta serialized = docToJsonMeta(doc);
            GoliathAccount account = GoliathAccount.deserialize(serialized);
            accountList.add(account);
        }
        return accountList;
    }

    @Override
    public void removeGoliathAccount(GoliathAccount account) {
        goliathAccounts.deleteOne(new BasicDBObject("_id", account.getId()));
    }

    @Override
    public void close() {
        mongoClient.close();
    }

    private CodecRegistry codecRegistries() {
        return CodecRegistries.fromRegistries(
                // save uuids as UUID, instead of LUUID
                CodecRegistries.fromProviders(new UuidCodecProvider(UuidRepresentation.STANDARD)),
                MongoClientSettings.getDefaultCodecRegistry()
        );
    }
}
