package net.hypixel.network.packet.balance.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.server.BasicServerReport;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMeta;

import java.util.ArrayList;
import java.util.List;

@PacketInfo(name = "list_instances_response")
public class ResponseListInstances extends ConnResponse {
    private final List<BasicServerReport> reportList;
    public ResponseListInstances(List<BasicServerReport> reportList) {
        this.reportList = reportList;
    }
    public ResponseListInstances(JsonMeta meta) {
        this.reportList = new ArrayList<>();
        for (String key : meta.getKeys()) {
            JsonMeta data = meta.get(key);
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
            meta.set(i + "", report.serialize());
        }
        return meta;
    }
}
