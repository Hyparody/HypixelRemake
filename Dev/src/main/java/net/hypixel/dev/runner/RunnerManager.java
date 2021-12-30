package net.hypixel.dev.runner;

import net.hypixel.network.base.server.ServerType;
import net.hypixel.util.FileUtil;

import java.io.File;
import java.util.List;

public class RunnerManager {
    private MasterRunnerTab masterTab;
    private List<RunnerTab> runningTasks;

    private File runningDirectory;
    private File sourceFile;

    RunnerManager() {
        this.runningDirectory = new File("runner");
        this.runningDirectory.mkdirs();

        this.sourceFile = new File(System.getenv("HYPARODY_SOURCE"));
    }

    public MasterRunnerTab createMasterTab() {
        if (this.masterTab != null) return this.masterTab; // Never create multiple MasterControl instances

        File dir = new File(this.runningDirectory, "master_control");
        if (dir.exists()) FileUtil.recursiveDelete(dir);

        dir.mkdirs();

        File jar = new File(dir, "MasterControl.jar");
        File srcFile = new File(sourceFile, "MasterControl-1.0-SNAPSHOT.jar");
        if (!FileUtil.compare(srcFile, jar)) FileUtil.copyFile(srcFile, jar);


        return this.masterTab = new MasterRunnerTab(jar);
    }

    public RunnerTab createServerManager(ServerType type) {
//        ServerManagerConfig config = new ServerManagerConfig(
//                "127.0.0.1",
//        )
        return null;
    }
}
