package net.hypixel.network.master.database;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import net.ultragrav.serializer.JsonMeta;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.UUID;

public class HypMongo extends HypixelDatabase {
    MongoClient mongoClient;
    public MongoCollection<Document> playerData;
    private MongoCredential credential;

    public HypMongo(MongoCredential credential) {
        this.credential = credential;
    }

    @Override
    public void init(String remote, int port) {
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(""))
                .credential(credential)
                .build();
        mongoClient = MongoClients.create(settings);
        playerData = mongoClient.getDatabase("hyparody").getCollection("player_data");
    }

    @Override
    public JsonMeta getPlayerData(UUID player) {
        return docToJsonMeta(playerData.find(Filters.eq("_id", new ObjectId(player.toString()))).first());
    }

    @Override
    public void upsertPlayerData(UUID player, JsonMeta meta) {
        playerData.updateOne(Filters.eq("_id", new ObjectId(player.toString())), jsonMetaToDocumentUpdate(meta));
    }

    private Document jsonMetaToDocument(JsonMeta meta) {
        return new Document(meta.asMap());
    }

    private Document jsonMetaToDocumentUpdate(JsonMeta meta) {
        return new Document(meta.reduce().asMap()); // Would this work?
        //TODO
        //Find updated paths, then use Updates.set(path, value) and Updates.combine(updates)
//        return new Document();
    }

    private JsonMeta docToJsonMeta(Document doc) {
        return new JsonMeta(doc);
    }

    @Override
    public void close() {
        mongoClient.close();
    }
}
