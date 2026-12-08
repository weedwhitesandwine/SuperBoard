package io.github.weedwhitesandwine.superboard;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.ZoneId;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * A tiny web page the tablet serves on the home Wi-Fi while "Add a calendar" is open, so the long calendar
 * address can be pasted on a phone instead of typed on e-ink. The page lives at a random path shown only in
 * the QR code on the tablet's screen, and the server stops when that screen closes.
 */
final class AddServer {
    interface Listener {
        void added(String name, int count);
    }

    private final Prefs prefs;
    private final Listener listener;
    private final String token;
    private ServerSocket ss;
    private volatile boolean running;
    String ip;
    int port;

    AddServer(Prefs p, Listener l) {
        prefs = p;
        listener = l;
        String abc = "abcdefghjkmnpqrstuvwxyz23456789";
        SecureRandom r = new SecureRandom();
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 6; i++) b.append(abc.charAt(r.nextInt(abc.length())));
        token = b.toString();
    }

    /** Starts listening; false if the tablet has no Wi-Fi address. */
    boolean start() {
        ip = wifiAddress();
        if (ip == null) return false;
        for (int p = 8737; p < 8747 && ss == null; p++) {
            try {
                ss = new ServerSocket(p);
                port = p;
            } catch (Exception ignored) {
            }
        }
        if (ss == null) return false;
        running = true;
        Thread t = new Thread(this::loop, "superboard-add");
        t.setDaemon(true);
        t.start();
        return true;
    }

    void stop() {
        running = false;
        try {
            if (ss != null) ss.close();
        } catch (Exception ignored) {
        }
    }

    String address() {
        return "http://" + ip + ":" + port + "/" + token;
    }

    static String wifiAddress() {
        String any = null;
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback()) continue;
                for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                    if (!(a instanceof Inet4Address) || !a.isSiteLocalAddress()) continue;
                    if (ni.getName().startsWith("wlan")) return a.getHostAddress();
                    if (any == null) any = a.getHostAddress();
                }
            }
        } catch (Exception ignored) {
        }
        return any;
    }

    private void loop() {
        while (running) {
            try (Socket s = ss.accept()) {
                s.setSoTimeout(15000);
                handle(s);
            } catch (Exception ignored) {
            }
        }
    }

    // ---------------------------------------------------------------- one request
    private void handle(Socket s) throws Exception {
        InputStream in = s.getInputStream();
        String head = readHead(in);
        if (head == null) return;
        String[] first = head.split("\r\n", 2)[0].split(" ");
        if (first.length < 2) return;
        String method = first[0], path = first[1];
        int len = 0;
        for (String l : head.split("\r\n")) if (l.toLowerCase().startsWith("content-length:")) len = Integer.parseInt(l.substring(15).trim());
        OutputStream out = s.getOutputStream();
        if (!path.equals("/" + token)) {
            send(out, 404, "<p>Not here.</p>");
            return;
        }
        if (method.equals("GET")) {
            send(out, 200, page(null, false, "", "", Calendars.freeMark(prefs)));
            return;
        }
        if (!method.equals("POST") || len <= 0 || len > 16384) {
            send(out, 400, "<p>Bad request.</p>");
            return;
        }
        byte[] body = new byte[len];
        int got = 0;
        while (got < len) {
            int n = in.read(body, got, len - got);
            if (n < 0) break;
            got += n;
        }
        Map<String, String> form = form(new String(body, 0, got, StandardCharsets.UTF_8));
        String url = form.getOrDefault("url", ""), name = form.getOrDefault("name", "").trim();
        int mark;
        try {
            mark = Math.max(0, Math.min(2, Integer.parseInt(form.getOrDefault("mark", "0"))));
        } catch (Exception e) {
            mark = 0;
        }
        try {
            String u = Calendars.normalise(url);
            String text = Calendars.download(u);
            ZoneId z = prefs.zone();
            int count = Calendars.countAhead(text, z);
            if (name.isEmpty()) name = Calendars.feedName(text);
            if (name.isEmpty()) name = I18n.t("calendar");
            if (name.length() > 40) name = name.substring(0, 40);
            Calendars.add(prefs, name, u, mark);
            listener.added(name, count);
            send(out, 200, page(I18n.f("added", name, I18n.events(count)), false, "", "", Calendars.freeMark(prefs)));
        } catch (Calendars.Problem p) {
            send(out, 200, page(p.words(), true, url, name, mark));
        }
    }

    private static String readHead(InputStream in) throws Exception {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int c, state = 0;
        while ((c = in.read()) >= 0) {
            b.write(c);
            if (b.size() > 16384) return null;
            state = (c == '\r' && (state == 0 || state == 2)) || (c == '\n' && (state == 1 || state == 3)) ? state + 1 : 0;
            if (state == 4) return b.toString("UTF-8");
        }
        return null;
    }

    private static Map<String, String> form(String body) {
        Map<String, String> m = new HashMap<>();
        for (String kv : body.split("&")) {
            int eq = kv.indexOf('=');
            if (eq <= 0) continue;
            try {
                m.put(URLDecoder.decode(kv.substring(0, eq), "UTF-8"), URLDecoder.decode(kv.substring(eq + 1), "UTF-8"));
            } catch (Exception ignored) {
            }
        }
        return m;
    }

    private static void send(OutputStream out, int code, String html) throws Exception {
        byte[] b = html.getBytes(StandardCharsets.UTF_8);
        String status = code == 200 ? "OK" : code == 404 ? "Not Found" : "Bad Request";
        String h = "HTTP/1.1 " + code + " " + status + "\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + b.length
                + "\r\nCache-Control: no-store\r\nReferrer-Policy: no-referrer\r\nConnection: close\r\n\r\n";
        out.write(h.getBytes(StandardCharsets.UTF_8));
        out.write(b);
        out.flush();
    }

    static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    // ---------------------------------------------------------------- the phone's page
    private String page(String msg, boolean bad, String url, String name, int mark) {
        String lang = I18n.lang.equals("zht") ? "zh-Hant" : I18n.lang.equals("zh") ? "zh-Hans" : I18n.lang;
        StringBuilder marks = new StringBuilder();
        String[] mk = {"mark_solid", "mark_outline", "mark_stripes"};
        String[] sw = {"background:#111", "border:3px solid #111", "border:2px solid #111;background:repeating-linear-gradient(135deg,#111 0 3px,#fff 3px 7px)"};
        for (int i = 0; i < 3; i++)
            marks.append("<label class=m><input type=radio name=mark value=").append(i).append(i == mark ? " checked" : "").append("><span><i style=\"")
                    .append(sw[i]).append("\"></i>").append(esc(I18n.t(mk[i]))).append("</span></label>");
        return "<!DOCTYPE html><html lang=" + lang + "><head><meta charset=utf-8><meta name=viewport content=\"width=device-width,initial-scale=1\">"
                + "<title>SuperBoard</title><style>"
                + "body{margin:0;font:17px/1.45 system-ui,sans-serif;background:#fff;color:#111}"
                + "main{max-width:520px;margin:0 auto;padding:22px 18px 40px}"
                + "h1{font-size:26px;line-height:1.15;margin:0 0 4px}"
                + ".sub{color:#444;font-size:15px;margin:0 0 18px}"
                + "label.f{display:block;font-weight:700;font-size:15px;margin:16px 0 6px}"
                + "textarea,input[type=text]{box-sizing:border-box;width:100%;font:16px/1.35 system-ui,sans-serif;border:2px solid #888;border-radius:10px;padding:10px;color:#111;background:#fff}"
                + "textarea{height:96px;resize:vertical}"
                + ".ms{display:flex;gap:8px}.m{flex:1}.m input{position:absolute;opacity:0}"
                + ".m span{display:flex;gap:8px;align-items:center;justify-content:center;border:2px solid #bbb;border-radius:10px;padding:10px 4px;font-size:15px}"
                + ".m i{display:inline-block;width:14px;height:14px;border-radius:3px;box-sizing:border-box}"
                + ".m input:checked+span{border:3px solid #111;font-weight:700}.m input:focus-visible+span{outline:3px solid #1d4ed8}"
                + "button{margin-top:22px;width:100%;font:700 18px system-ui,sans-serif;background:#111;color:#fff;border:0;border-radius:12px;padding:15px}"
                + ".msg{border-radius:12px;padding:12px 14px;margin:0 0 6px;font-weight:600}.ok{background:#e8f5ec;border:2px solid #1a7f37}.bad{background:#fdeceb;border:2px solid #b42318}"
                + "a{color:#1d4ed8}.help{margin-top:22px;font-size:15px}"
                + "</style></head><body><main>"
                + "<h1>" + esc(I18n.t("ph_title")) + "</h1><p class=sub>" + esc(I18n.t("ph_sub")) + "</p>"
                + (msg == null ? "" : "<p class=\"msg " + (bad ? "bad" : "ok") + "\">" + esc(msg) + "</p>")
                + "<form method=post action=\"/" + token + "\">"
                + "<label class=f for=url>" + esc(I18n.t("ph_addr")) + "</label>"
                + "<textarea id=url name=url required autocapitalize=off autocorrect=off spellcheck=false placeholder=\"https://…/basic.ics\">" + esc(url) + "</textarea>"
                + "<label class=f for=name>" + esc(I18n.t("ph_name")) + "</label>"
                + "<input type=text id=name name=name maxlength=40 value=\"" + esc(name) + "\" placeholder=\"" + esc(I18n.t("ph_name_hint")) + "\">"
                + "<label class=f>" + esc(I18n.t("ph_mark")) + "</label><div class=ms>" + marks + "</div>"
                + "<button type=submit>" + esc(I18n.t("ph_send")) + "</button></form>"
                + "<p class=help><a href=\"https://github.com/weedwhitesandwine/SuperBoard#calendars\" rel=noreferrer>" + esc(I18n.t("ph_help")) + "</a></p>"
                + "</main></body></html>";
    }
}
