package de.codingair.tradesystem.proxy.velocity.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import de.codingair.codingapi.tools.time.Timer;
import de.codingair.packetmanagement.utils.Proxy;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;

public abstract class VelocityPlugin implements Proxy {
    private String name;
    private String version;

    protected void loadPluginJson() {
        JsonObject json = new Gson().fromJson(new InputStreamReader(getResourceAsStream("velocity-plugin.json")), JsonObject.class);
        this.name = json.get("name").getAsString();
        this.version = json.get("version").getAsString();
    }

    protected void log(String message) {
        System.out.println(message);
    }

    public @NotNull File getDataFolder() {
        return new File("./plugins/" + getName() + "/");
    }

    public final InputStream getResourceAsStream(String name) {
        return this.getClass().getClassLoader().getResourceAsStream(name);
    }

    public final URL getResource(String name) {
        return this.getClass().getClassLoader().getResource(name);
    }

    public String getName() {
        return name;
    }

    public @NotNull String getVersion() {
        return this.version;
    }

    protected void printConsoleInfo(String info, Runnable runnable) {
        Timer timer = new Timer();
        timer.start();

        log(" ");
        log(info);

        runnable.run();

        log("> Finished (took " + timer.result() + ")");
        log(" ");
    }
}