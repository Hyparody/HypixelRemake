package net.hypixel.network.packet.balance.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.server.BasicServerReport;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.ArrayList;
import java.util.List;

@PacketInfo(name = "list_lobbies_response")
public class ResponseListLobbies extends ConnResponse {
    private final List<BasicServerReport> reportList;

    public ResponseListLobbies(List<BasicServerReport> reportList) {
        this.reportList = reportList;
    }

    public ResponseListLobbies(JsonMeta meta) {
        this.reportList = new ArrayList<>();
        for (String key : meta.getKeys()) {
            JsonMeta data = meta.get(key);
            if (data == null) {
                reportList.add(null);
                continue;
            }
            BasicServerReport report = BasicServerReport.deserialize(data);
            reportList.add(report);
        }
    }

    public List<BasicServerReport> getReportList() {
        return reportList;
    }

    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        for (int i = 0; i < reportList.size(); i++) {
            BasicServerReport report = reportList.get(i);
            if (report == null) {
                meta.set(i + "", null);
                continue;
            }
            meta.set(i + "", report.serialize());
        }
        return meta;
    }
}
