package net.hypixel.network.master.database;

import com.mongodb.BasicDBObject;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import net.hypixel.network.master.goliath.GoliathAccount;
import net.ultragrav.serializer.JsonMeta;
import org.bson.Document;
import org.bson.types.ObjectId;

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
        playerData = mongoClient.getDatabase("hyparody").getCollection("player_data");
        goliathAccounts = mongoClient.getDatabase("hyparody").getCollection("goliath_accounts");
    }

    @Override
    public JsonMeta getPlayerData(UUID player) {
        return docToJsonMeta(playerData.find(new BasicDBObject("_id", player.toString())).first());
//        return docToJsonMeta(playerData.find(Filters.eq("_id", new ObjectId(player.toString()))).first());
    }

    @Override
    public void upsertPlayerData(UUID player, JsonMeta meta) {
        playerData.updateOne(
                new BasicDBObject("_id", player.toString()),
                new Document("$set",
                        jsonMetaToDocument(meta).append("_id", player.toString())
                ),
                UPSERT
        );
    }

    private Document jsonMetaToDocument(JsonMeta meta) {
        if (meta == null) return null;
        return new Document(meta.asMap());
    }

    private Document jsonMetaToDocumentUpdate(JsonMeta meta) {
        return new Document(meta.reduce().asMap());
    }

    private JsonMeta docToJsonMeta(Document doc) {
        if (doc == null) return null;
        JsonMeta ret = new JsonMeta();
        for (Map.Entry<String, Object> ent : doc.entrySet()) {
            if (ent.getValue() instanceof Document) {
                ret.set(ent.getKey(), docToJsonMeta((Document) ent.getValue()));
            } else {
                ret.set(ent.getKey(), ent.getValue());
            }
        }
        return ret;
    }

    private ObjectId uuidToObjectId(UUID id) {
        return new ObjectId(id.toString().replaceAll("-", ""));
    }

    //Goliath


    @Override
    public void upsertGoliathAccount(GoliathAccount account) {
        JsonMeta meta = account.serialize();
        UUID accountId = account.getId();
        goliathAccounts.updateOne(
                new BasicDBObject("_id", uuidToObjectId(accountId)),
                new Document("$set", jsonMetaToDocument(meta).append("_id", uuidToObjectId(accountId))),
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
}
