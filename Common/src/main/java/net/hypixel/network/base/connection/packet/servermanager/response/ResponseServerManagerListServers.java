package net.hypixel.network.base.connection.packet.servermanager.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.server.BasicServerReport;
import net.ultragrav.serializer.Meta;

import java.util.ArrayList;
import java.util.List;

public class ResponseServerManagerListServers extends ConnResponse {

    private final List<BasicServerReport> reportList;

    public ResponseServerManagerListServers(List<BasicServerReport> reportList) {
        this.reportList = reportList;
    }

    public List<BasicServerReport> getReportList() {
        return reportList;
    }

    public ResponseServerManagerListServers(Meta meta) {
        reportList = new ArrayList<>();
        int size = meta.get("size");
        for (int i = 0; i < size; i++) {
            reportList.add(BasicServerReport.deserialize(meta.get("" + i)));
        }
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("size", reportList.size());
        for (int i = 0; i < reportList.size(); i++) {
            meta.set("" + i, reportList.get(i).serialize());
        }
        return meta;
    }
}
