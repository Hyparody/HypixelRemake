package net.hypixel.network.base.connection.packet.balance.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.server.BasicServerReport;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.Meta;

import java.util.ArrayList;
import java.util.List;

public class ResponseListInstances extends ConnResponse {
    private final List<BasicServerReport> reportList;
    public ResponseListInstances(List<BasicServerReport> reportList) {
        this.reportList = reportList;
    }
    public ResponseListInstances(Meta meta) {
        this.reportList = new ArrayList<>();
        JsonMeta jsonMeta = meta.toJsonMeta();
        for (String key : jsonMeta.getKeys()) {
            JsonMeta data = jsonMeta.get(key);
            BasicServerReport report = BasicServerReport.deserialize(data);
            reportList.add(report);
        }
    }

    public List<BasicServerReport> getReportList() {
        return reportList;
    }

    public Meta serialize() {
        JsonMeta jsonMeta = new JsonMeta();
        for (int i = 0; i < reportList.size(); i++) {
            BasicServerReport report = reportList.get(i);
            jsonMeta.set(i + "", report.serialize());
        }
        return jsonMeta.toMeta();
    }
}
