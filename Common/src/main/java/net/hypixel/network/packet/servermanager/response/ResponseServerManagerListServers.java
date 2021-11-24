package net.hypixel.network.packet.servermanager.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.server.BasicServerReport;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.ArrayList;
import java.util.List;

@PacketInfo(name = "list_servermanager_servers_response")
public class ResponseServerManagerListServers extends ConnResponse {

    private final List<BasicServerReport> reportList;

    public ResponseServerManagerListServers(List<BasicServerReport> reportList) {
        this.reportList = reportList;
    }

    public List<BasicServerReport> getReportList() {
        return reportList;
    }

    public ResponseServerManagerListServers(JsonMeta meta) {
        reportList = new ArrayList<>();
        int size = meta.get("size");
        for (int i = 0; i < size; i++) {
            reportList.add(BasicServerReport.deserialize(meta.get("" + i)));
        }
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("size", reportList.size());
        for (int i = 0; i < reportList.size(); i++) {
            meta.set("" + i, reportList.get(i).serialize());
        }
        return meta;
    }
}
