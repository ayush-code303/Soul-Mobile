package app.buddy.assistant;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkProperties;

import java.io.File;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Where Buddy's Linux downloads from (Settings → Agents and models → Download server). By default Alpine's own server
 * and npm's, which answer from near the user almost everywhere. Not everywhere: in mainland China they are slow or
 * blocked, Iran's link abroad has been mostly cut since early 2026, and Russia has had outages of the network Alpine's
 * server is on; the public DNS servers Buddy's Linux asks fail in the same places. So a server in the country can be
 * chosen, or any other by its address.
 *
 * A mirror serves the same Alpine files: the system image is still checked against its SHA-256, and apk checks every
 * package's signature, so the mirror need not be trusted for those. What npm installs (Codex, OpenCode) comes from
 * the mirror's npm registry where one is named, and there the registry itself vouches for the packages. Buddy's Linux
 * then asks the phone's own DNS servers first.
 *
 * The ones offered were tested from outside (2026-11-15): each serves the image with the right SHA-256, the v3.24
 * and edge indexes; the npm mirrors gave the same versions and integrity hashes as npm's own for Codex and OpenCode.
 */
final class Mirrors {
    static final String DEFAULT = "https://dl-cdn.alpinelinux.org/alpine", CUSTOM = "custom";
    private static final String NPM_CN = "https://registry.npmmirror.com/", DNS_CN = "223.5.5.5 119.29.29.29";

    /** One server: region is a string resource (0: none), npm a registry address ("": npm's own), dns extra servers. */
    static final class M {
        final String id, name, alpine, npm, dns;
        final int region;

        M(String id, String name, int region, String alpine, String npm, String dns) {
            this.id = id;
            this.name = name;
            this.region = region;
            this.alpine = alpine;
            this.npm = npm;
            this.dns = dns;
        }
    }

    /** The default first, then the mirrors offered (the user's own, "custom", is made from what they entered). */
    static final M[] ALL = {
            new M("", "", 0, DEFAULT, "", ""),
            new M("ustc", "USTC", R.string.setup_mirror_china, "https://mirrors.ustc.edu.cn/alpine", NPM_CN, DNS_CN),
            new M("tuna", "TUNA", R.string.setup_mirror_china, "https://mirrors.tuna.tsinghua.edu.cn/alpine", NPM_CN, DNS_CN),
            new M("aliyun", "Aliyun", R.string.setup_mirror_china, "https://mirrors.aliyun.com/alpine", NPM_CN, DNS_CN),
            new M("yandex", "Yandex", R.string.setup_mirror_russia, "https://mirror.yandex.ru/mirrors/alpine", "", "77.88.8.8"),
            new M("mobinhost", "Mobinhost", R.string.setup_mirror_iran, "https://mirror.mobinhost.com/alpine",
                    "https://mirror.abrha.net/repository/npm/", ""),
    };

    private Mirrors() {
    }

    /** The server in use. */
    static M current(Context c) {
        String id = Prefs.mirror(c);
        if (CUSTOM.equals(id)) {
            String a = Prefs.mirrorCustom(c, false);
            if (!a.isEmpty()) {
                String npm = npm(Prefs.mirrorCustom(c, true)); // (one saved with http:// before 3.1.0: npm's own instead)
                return new M(CUSTOM, "", 0, a, npm == null ? "" : npm, "");
            }
        }
        for (M m : ALL) if (m.id.equals(id)) return m;
        return ALL[0];
    }

    static boolean on(Context c) {
        return !current(c).id.isEmpty();
    }

    /** The Alpine address to download from, without a slash at its end. */
    static String alpine(Context c) {
        return current(c).alpine;
    }

    /** An address the user typed, tidied (no slash at its end), or null when it isn't one. */
    static String address(String typed) {
        String t = typed == null ? "" : typed.trim();
        while (t.endsWith("/")) t = t.substring(0, t.length() - 1);
        return t.matches("https?://[A-Za-z0-9.\\-]+(:\\d+)?(/[A-Za-z0-9._~/\\-]*)?") ? t : null;
    }

    /** An npm registry the user typed, "" for none, null when it can't be one: https only, as nothing else vouches for npm's packages. */
    static String npm(String typed) {
        if (typed == null || typed.trim().isEmpty()) return "";
        String a = address(typed);
        return a == null || !a.startsWith("https://") ? null : a + "/";
    }

    /**
     * Makes Buddy's Linux (if installed) use the chosen server: apk's list of repositories, npm's registry and the DNS
     * servers. Cheap when nothing changes; called before installs and each time the helper is synced, since the
     * phone's DNS servers change with the network.
     */
    static synchronized void apply(Context c) {
        File root = Linux.root(c);
        if (!Linux.installed(c)) return;
        try {
            M m = current(c);
            // (any of these files may be a link of the user's to another one in Linux)
            String repos = LinuxPath.followed(root, "etc/apk/repositories"), was = read(root, repos);
            if (!was.isEmpty()) {
                // each line is "[@tag ]<address>/<v3.24 or edge>/<main, community or testing>": the address changes
                String now = was.replaceAll("(?m)^(@\\S+\\s+)?\\S+?/(v\\d+\\.\\d+|edge)/(main|community|testing)[ \\t]*$",
                        "$1" + java.util.regex.Matcher.quoteReplacement(m.alpine) + "/$2/$3");
                if (!now.equals(was)) LinuxPath.write(root, repos, now, 0644);
            }
            // npm's registry: only a line Buddy wrote itself is taken out again
            String npmrc = LinuxPath.followed(root, "root/.npmrc"), rc = read(root, npmrc), ours = Prefs.mirrorNpm(c);
            String line = m.npm.isEmpty() ? "" : "registry=" + m.npm;
            if (!ours.equals(line)) {
                if (!ours.isEmpty()) rc = ("\n" + rc).replace("\n" + ours + "\n", "\n").substring(1);
                if (!line.isEmpty()) rc += (rc.isEmpty() || rc.endsWith("\n") ? "" : "\n") + line + "\n";
                LinuxPath.write(root, npmrc, rc, 0600); // (it can hold a sign-in)
                Prefs.setMirrorNpm(c, line);
            }
            // Always use the active network's DNS servers (IPv4 + global IPv6, max 3 for musl) plus fallbacks, even on
            // the default mirror: carriers (e.g. 5G/NAT64) and firewalls often block raw UDP port 53 to 8.8.8.8/1.1.1.1.
            String resolv = LinuxPath.followed(root, "etc/resolv.conf"), has = read(root, resolv), mine = Prefs.mirrorDns(c);
            NetworkDns nd = networkDns(c);
            String dns = buildResolvConf(nd, m.dns);
            if ((has.isEmpty() || has.equals(Linux.DNS) || has.equals(mine)) && !dns.equals(has)) {
                LinuxPath.write(root, resolv, dns, 0644);
                Prefs.setMirrorDns(c, dns);
            }
            // When Android Private DNS (DoT) is active or the link reports no DNS servers, raw UDP port 53 from inside
            // proot often fails even though Android's own netd resolver works. Proactively seed /etc/hosts using netd.
            if (nd.privateDns || nd.servers.isEmpty()) {
                seedHosts(c, false);
            } else if (!nd.key.equals(lastNetKey)) {
                lastNetKey = nd.key;
                clearSeededHosts(c);
            }
        } catch (Exception e) {
            android.util.Log.w("Buddy", "download server not applied", e);
        }
    }

    private static final String HOSTS_START = "# soul-dns-start";
    private static final String HOSTS_END = "# soul-dns-end";
    private static final String[] IPV4_FALLBACK = {"8.8.8.8", "1.1.1.1"};
    private static final String[] IPV6_FALLBACK = {"2001:4860:4860::8888", "2606:4700:4700::1111"};
    private static final String[] CORE_HOSTS = {
            "dl-cdn.alpinelinux.org",
            "registry.npmjs.org",
            "github.com",
            "api.github.com",
            "codeload.github.com",
            "objects.githubusercontent.com",
            "release-assets.githubusercontent.com",
            "raw.githubusercontent.com",
            "deb.debian.org",
            "snapshot.debian.org",
            "ports.ubuntu.com",
            "pypi.org",
            "files.pythonhosted.org",
            "claude.ai",
            "downloads.claude.ai",
            "api.anthropic.com",
            "x.ai",
            "api.x.ai",
            "dev.meta.ai",
            "api.meta.ai",
            "antigravity-cli-auto-updater-974169037036.us-central1.run.app",
            "storage.googleapis.com",
            "generativelanguage.googleapis.com",
            "chatgpt.com",
            "api.openai.com",
            "opencode.ai",
            "api.githubcopilot.com",
            "api.mistral.ai",
    };
    private static volatile String lastNetKey = "";
    private static volatile String seededKey = "";
    private static volatile long seededAt = 0;

    private static final class NetworkDns {
        final java.util.List<String> servers = new java.util.ArrayList<>();
        boolean hasIpv4;
        boolean hasIpv6;
        boolean privateDns;
        String key = "";
    }

    private static NetworkDns networkDns(Context c) {
        NetworkDns nd = new NetworkDns();
        try {
            ConnectivityManager cm = c.getSystemService(ConnectivityManager.class);
            if (cm == null) return nd;
            LinkProperties lp = cm.getLinkProperties(cm.getActiveNetwork());
            if (lp == null) return nd;
            nd.privateDns = lp.isPrivateDnsActive();
            for (android.net.LinkAddress la : lp.getLinkAddresses()) {
                InetAddress a = la.getAddress();
                if (a == null || a.isLoopbackAddress() || a.isLinkLocalAddress() || a.isAnyLocalAddress()) continue;
                if (a instanceof Inet4Address) nd.hasIpv4 = true;
                else nd.hasIpv6 = true;
            }
            java.util.List<String> v4 = new java.util.ArrayList<>();
            java.util.List<String> v6 = new java.util.ArrayList<>();
            for (InetAddress a : lp.getDnsServers()) {
                String addr = cleanIp(a);
                if (addr == null) continue;
                if (a instanceof Inet4Address) v4.add(addr);
                else v6.add(addr);
            }
            // Prefer the active link's address family so IPv6-only 5G networks don't stall on unreachable IPv4 DNS.
            if (nd.hasIpv6 && !nd.hasIpv4) {
                nd.servers.addAll(v6);
                nd.servers.addAll(v4);
            } else {
                nd.servers.addAll(v4);
                nd.servers.addAll(v6);
            }
            nd.key = (nd.privateDns ? "dot:" : "udp:") + (nd.hasIpv4 ? "4" : "") + (nd.hasIpv6 ? "6" : "")
                    + ":" + String.join(",", nd.servers);
        } catch (Exception ignored) { // no network right now: fall back to public resolvers
        }
        return nd;
    }

    /** Builds resolv.conf with at most 3 deduplicated nameservers (musl MAXNS = 3) and fast retry options. */
    private static String buildResolvConf(NetworkDns nd, String mirrorDns) {
        java.util.LinkedHashSet<String> pick = new java.util.LinkedHashSet<>();
        for (String s : nd.servers) {
            if (pick.size() >= 3) break;
            pick.add(s);
        }
        if (mirrorDns != null) {
            for (String s : mirrorDns.split(" ")) {
                if (pick.size() >= 3) break;
                if (!s.isEmpty()) pick.add(s);
            }
        }
        String[] fallbacks = (nd.hasIpv6 && !nd.hasIpv4) ? IPV6_FALLBACK : IPV4_FALLBACK;
        for (String s : fallbacks) {
            if (pick.size() >= 3) break;
            pick.add(s);
        }
        String[] secondary = (nd.hasIpv6 && !nd.hasIpv4) ? IPV4_FALLBACK : IPV6_FALLBACK;
        for (String s : secondary) {
            if (pick.size() >= 3) break;
            pick.add(s);
        }
        StringBuilder b = new StringBuilder();
        for (String s : pick) b.append("nameserver ").append(s).append('\n');
        b.append("options timeout:3 attempts:3\n");
        return b.toString();
    }

    private static String cleanIp(InetAddress a) {
        if (a == null || a.isLoopbackAddress() || a.isLinkLocalAddress() || a.isAnyLocalAddress()) return null;
        String h = a.getHostAddress();
        if (h == null || h.isEmpty()) return null;
        int pct = h.indexOf('%');
        return pct >= 0 ? h.substring(0, pct) : h;
    }

    private static String hostOf(String url) {
        try {
            if (url == null || url.isEmpty()) return null;
            return new java.net.URI(url).getHost();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Resolves Alpine and agent download hosts through Android's netd resolver (which works over Private DNS/DoT,
     * 5G NAT64, 464XLAT and VPNs) and writes them into a managed block in /etc/hosts so apk/curl/npm/git/python
     * inside proot can connect even when raw UDP port 53 is blocked. Safe to call repeatedly; no-op on main thread.
     */
    static boolean seedHosts(Context c, boolean force) {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) return false;
        File root = Linux.root(c);
        if (!Linux.installed(c)) return false;
        M m = current(c);
        NetworkDns nd = networkDns(c);
        String key = nd.key + "|" + m.alpine + "|" + m.npm;
        long now = android.os.SystemClock.elapsedRealtime();
        if (!force && key.equals(seededKey) && now - seededAt < 5 * 60_000L) return false;
        java.util.LinkedHashSet<String> hosts = new java.util.LinkedHashSet<>();
        String alpineHost = hostOf(m.alpine);
        if (alpineHost != null) hosts.add(alpineHost);
        String npmHost = hostOf(m.npm);
        if (npmHost != null) hosts.add(npmHost);
        java.util.Collections.addAll(hosts, CORE_HOSTS);

        java.util.Map<String, java.util.List<String>> resolved = new java.util.concurrent.ConcurrentHashMap<>();
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(6);
        java.util.List<java.util.concurrent.Future<?>> jobs = new java.util.ArrayList<>();
        for (String h : hosts) {
            jobs.add(pool.submit(() -> {
                try {
                    java.util.List<String> ips = new java.util.ArrayList<>();
                    for (InetAddress a : InetAddress.getAllByName(h)) {
                        String ip = cleanIp(a);
                        if (ip != null && !ips.contains(ip)) ips.add(ip);
                    }
                    if (!ips.isEmpty()) resolved.put(h, ips);
                } catch (Exception ignored) {
                }
            }));
        }
        pool.shutdown();
        try {
            pool.awaitTermination(8, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        pool.shutdownNow();
        if (resolved.isEmpty()) return false;

        StringBuilder block = new StringBuilder();
        block.append(HOSTS_START).append('\n');
        for (String h : hosts) {
            java.util.List<String> ips = resolved.get(h);
            if (ips == null) continue;
            for (String ip : ips) block.append(ip).append(' ').append(h).append('\n');
        }
        block.append(HOSTS_END).append('\n');

        try {
            String hostsPath = LinuxPath.followed(root, "etc/hosts");
            String existing = read(root, hostsPath);
            String base = stripManagedHosts(existing);
            if (base.trim().isEmpty()) base = "127.0.0.1 localhost\n::1 localhost\n";
            if (!base.endsWith("\n")) base += "\n";
            String updated = base + block;
            if (!updated.equals(existing)) LinuxPath.write(root, hostsPath, updated, 0644);
            seededKey = key;
            seededAt = now;
            return true;
        } catch (Exception e) {
            android.util.Log.w("Buddy", "hosts fallback not written", e);
            return false;
        }
    }

    private static void clearSeededHosts(Context c) {
        try {
            File root = Linux.root(c);
            String hostsPath = LinuxPath.followed(root, "etc/hosts");
            String existing = read(root, hostsPath);
            String stripped = stripManagedHosts(existing);
            if (!stripped.equals(existing)) LinuxPath.write(root, hostsPath, stripped, 0644);
            seededKey = "";
            seededAt = 0;
        } catch (Exception ignored) {
        }
    }

    private static String stripManagedHosts(String text) {
        if (text == null || text.isEmpty()) return "";
        int s = text.indexOf(HOSTS_START);
        if (s < 0) return text;
        int e = text.indexOf(HOSTS_END, s);
        if (e < 0) return text;
        int after = e + HOSTS_END.length();
        if (after < text.length() && text.charAt(after) == '\n') after++;
        return text.substring(0, s) + text.substring(after);
    }

    /** The file's text, "" when there is none. */
    private static String read(File root, String path) throws java.io.IOException {
        try {
            return new String(LinuxPath.read(root, path, Integer.MAX_VALUE), StandardCharsets.UTF_8);
        } catch (java.io.FileNotFoundException e) {
            return "";
        }
    }
}
