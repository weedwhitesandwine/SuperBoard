package io.github.weedwhitesandwine.superboard;

/** Everything SuperBoard can show: news sources, markets, leagues, languages. All checked by hand. */
final class Catalog {
    private Catalog() {}

    // ---- news: {group key, id, name, short tag, url, kind}; kind "rss" covers RSS, RDF and Atom; "cnn" = CNN's text page
    static final String[][] SOURCES = {
        {"g_world", "bbcworld", "BBC World", "BBC", "https://feeds.bbci.co.uk/news/world/rss.xml", "rss"},
        {"g_world", "aljazeera", "Al Jazeera", "Al Jazeera", "https://www.aljazeera.com/xml/rss/all.xml", "rss"},
        {"g_world", "dw", "DW", "DW", "https://rss.dw.com/rdf/rss-en-all", "rss"},
        {"g_world", "france24", "France 24", "France 24", "https://www.france24.com/en/rss", "rss"},
        {"g_na", "cnn", "CNN", "CNN", "https://lite.cnn.com", "cnn"},
        {"g_na", "fox", "Fox News", "Fox News", "https://moxie.foxnews.com/google-publisher/latest.xml", "rss"},
        {"g_na", "nyt", "New York Times", "NYT", "https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml", "rss"},
        {"g_na", "wsj", "Wall Street Journal", "WSJ", "https://feeds.content.dowjones.io/public/rss/RSSWorldNews", "rss"},
        {"g_na", "wapo", "Washington Post", "WaPo", "https://feeds.washingtonpost.com/rss/world", "rss"},
        {"g_na", "npr", "NPR", "NPR", "https://feeds.npr.org/1001/rss.xml", "rss"},
        {"g_na", "cbs", "CBS News", "CBS", "https://www.cbsnews.com/latest/rss/main", "rss"},
        {"g_na", "abcus", "ABC News", "ABC", "https://abcnews.go.com/abcnews/topstories", "rss"},
        {"g_na", "nbc", "NBC News", "NBC", "https://feeds.nbcnews.com/nbcnews/public/news", "rss"},
        {"g_na", "cnbc", "CNBC", "CNBC", "https://search.cnbc.com/rs/search/combinedcms/view.xml?partnerId=wrss01&id=100003114", "rss"},
        {"g_na", "cbc", "CBC", "CBC", "https://www.cbc.ca/webfeed/rss/rss-topstories", "rss"},
        {"g_uk", "bbc", "BBC News", "BBC", "https://feeds.bbci.co.uk/news/rss.xml", "rss"},
        {"g_uk", "sky", "Sky News", "Sky News", "https://feeds.skynews.com/feeds/rss/home.xml", "rss"},
        {"g_uk", "guardian", "The Guardian", "Guardian", "https://www.theguardian.com/world/rss", "rss"},
        {"g_uk", "independent", "The Independent", "Independent", "https://www.independent.co.uk/news/rss", "rss"},
        {"g_uk", "rte", "RTÉ News", "RTÉ", "https://www.rte.ie/feeds/rss/?index=/news/", "rss"},
        {"g_uk", "irishtimes", "The Irish Times", "Irish Times", "https://www.irishtimes.com/arc/outboundfeeds/feed-irish-news/", "rss"},
        {"g_eu", "euronews", "Euronews", "Euronews", "https://www.euronews.com/rss", "rss"},
        {"g_eu", "politico", "Politico Europe", "Politico", "https://www.politico.eu/feed/", "rss"},
        {"g_eu", "lemondeen", "Le Monde in English", "Le Monde", "https://www.lemonde.fr/en/rss/une.xml", "rss"},
        {"g_es", "elpais", "El País", "El País", "https://feeds.elpais.com/mrss-s/pages/ep/site/elpais.com/portada", "rss"},
        {"g_es", "elmundo", "El Mundo", "El Mundo", "https://www.elmundo.es/rss/portada.xml", "rss"},
        {"g_es", "bbcmundo", "BBC Mundo", "BBC Mundo", "https://feeds.bbci.co.uk/mundo/rss.xml", "rss"},
        {"g_fr", "lemonde", "Le Monde", "Le Monde", "https://www.lemonde.fr/rss/une.xml", "rss"},
        {"g_fr", "franceinfo", "franceinfo", "franceinfo", "https://www.francetvinfo.fr/titres.rss", "rss"},
        {"g_fr", "figaro", "Le Figaro", "Le Figaro", "https://www.lefigaro.fr/rss/figaro_actualites.xml", "rss"},
        {"g_de", "tagesschau", "tagesschau", "tagesschau", "https://www.tagesschau.de/xml/rss2/", "rss"},
        {"g_de", "spiegel", "Der Spiegel", "Spiegel", "https://www.spiegel.de/schlagzeilen/index.rss", "rss"},
        {"g_de", "faz", "FAZ", "FAZ", "https://www.faz.net/rss/aktuell/", "rss"},
        {"g_it", "repubblica", "la Repubblica", "Repubblica", "https://www.repubblica.it/rss/homepage/rss2.0.xml", "rss"},
        {"g_it", "ansa", "ANSA", "ANSA", "https://www.ansa.it/sito/ansait_rss.xml", "rss"},
        {"g_zh", "bbczh", "BBC 中文 (简体)", "BBC 中文", "https://feeds.bbci.co.uk/zhongwen/simp/rss.xml", "rss"},
        {"g_zh", "bbczht", "BBC 中文 (繁體)", "BBC 中文", "https://feeds.bbci.co.uk/zhongwen/trad/rss.xml", "rss"},
        {"g_zh", "nytcn", "纽约时报中文网", "纽约时报", "https://cn.nytimes.com/rss/", "rss"},
        {"g_zh", "dwzh", "DW 中文", "DW 中文", "https://rss.dw.com/rdf/rss-chi-all", "rss"},
        {"g_zh", "rfizh", "RFI 中文", "RFI", "https://www.rfi.fr/cn/rss", "rss"},
        {"g_zh", "rthk", "香港電台 本地", "RTHK", "https://rthk9.rthk.hk/rthk/news/rss/c_expressnews_clocal.xml", "rss"},
        {"g_zh", "rthkw", "香港電台 國際", "RTHK", "https://rthk9.rthk.hk/rthk/news/rss/c_expressnews_cinternational.xml", "rss"},
        {"g_zh", "scmp", "South China Morning Post", "SCMP", "https://www.scmp.com/rss/91/feed", "rss"},
        {"g_zh", "globaltimes", "Global Times", "Global Times", "https://www.globaltimes.cn/rss/outbrain.xml", "rss"},
        {"g_ja", "nhk", "NHK ニュース", "NHK", "https://www.nhk.or.jp/rss/news/cat0.xml", "rss"},
        {"g_ja", "yahoojp", "Yahoo!ニュース", "Yahoo!", "https://news.yahoo.co.jp/rss/topics/top-picks.xml", "rss"},
        {"g_ja", "asahi", "朝日新聞", "朝日", "https://www.asahi.com/rss/asahi/newsheadlines.rdf", "rss"},
        {"g_ja", "japantimes", "The Japan Times", "Japan Times", "https://www.japantimes.co.jp/feed/", "rss"},
        {"g_ja", "nikkeiasia", "Nikkei Asia", "Nikkei Asia", "https://asia.nikkei.com/rss/feed/nar", "rss"},
        {"g_ap", "abcau", "ABC News (Australia)", "ABC", "https://www.abc.net.au/news/feed/51120/rss.xml", "rss"},
    };
    static final String[] SOURCE_GROUPS = {"g_world", "g_na", "g_uk", "g_eu", "g_es", "g_fr", "g_de", "g_it", "g_zh", "g_ja", "g_ap"};

    // ---- markets: {group key, id, Yahoo symbol, name (or i18n key starting with "m_"), kind}; kind "bp" = yield
    static final String[][] MARKETS = {
        {"mg_jp", "n225", "^N225", "Nikkei 225", "%"},
        {"mg_us", "dji", "^DJI", "Dow Jones", "%"},
        {"mg_us", "spx", "^GSPC", "S&P 500", "%"},
        {"mg_us", "ixic", "^IXIC", "Nasdaq Composite", "%"},
        {"mg_us", "ndx", "^NDX", "Nasdaq 100", "%"},
        {"mg_us", "rut", "^RUT", "Russell 2000", "%"},
        {"mg_us", "sox", "^SOX", "SOX", "%"},
        {"mg_us", "vix", "^VIX", "VIX", "%"},
        {"mg_eu", "ftse", "^FTSE", "FTSE 100", "%"},
        {"mg_eu", "ftmc", "^FTMC", "FTSE 250", "%"},
        {"mg_eu", "dax", "^GDAXI", "DAX", "%"},
        {"mg_eu", "cac", "^FCHI", "CAC 40", "%"},
        {"mg_eu", "sx5e", "^STOXX50E", "Euro Stoxx 50", "%"},
        {"mg_eu", "sxxp", "^STOXX", "Stoxx Europe 600", "%"},
        {"mg_eu", "ibex", "^IBEX", "IBEX 35", "%"},
        {"mg_eu", "mib", "FTSEMIB.MI", "FTSE MIB", "%"},
        {"mg_eu", "aex", "^AEX", "AEX", "%"},
        {"mg_eu", "smi", "^SSMI", "SMI", "%"},
        {"mg_eu", "iseq", "^ISEQ", "ISEQ", "%"},
        {"mg_eu", "omx", "^OMX", "OMX Stockholm 30", "%"},
        {"mg_eu", "bel", "^BFX", "BEL 20", "%"},
        {"mg_eu", "atx", "^ATX", "ATX", "%"},
        {"mg_eu", "psi", "PSI20.LS", "PSI", "%"},
        {"mg_cn", "hsi", "^HSI", "Hang Seng", "%"},
        {"mg_cn", "hsce", "^HSCE", "Hang Seng China Ent.", "%"},
        {"mg_cn", "sse", "000001.SS", "Shanghai Composite", "%"},
        {"mg_cn", "szse", "399001.SZ", "Shenzhen Component", "%"},
        {"mg_cn", "csi300", "000300.SS", "CSI 300", "%"},
        {"mg_ap", "kospi", "^KS11", "KOSPI", "%"},
        {"mg_ap", "twii", "^TWII", "Taiex", "%"},
        {"mg_ap", "sensex", "^BSESN", "Sensex", "%"},
        {"mg_ap", "nifty", "^NSEI", "Nifty 50", "%"},
        {"mg_ap", "asx", "^AXJO", "ASX 200", "%"},
        {"mg_ap", "nzx", "^NZ50", "NZX 50", "%"},
        {"mg_ap", "sti", "^STI", "Straits Times", "%"},
        {"mg_ap", "jkse", "^JKSE", "Jakarta Composite", "%"},
        {"mg_am", "tsx", "^GSPTSE", "S&P/TSX", "%"},
        {"mg_am", "bvsp", "^BVSP", "Bovespa", "%"},
        {"mg_am", "mxx", "^MXX", "IPC Mexico", "%"},
        {"mg_bond", "us5", "^FVX", "m_us5", "bp"},
        {"mg_bond", "us10", "^TNX", "m_us10", "bp"},
        {"mg_bond", "us30", "^TYX", "m_us30", "bp"},
        {"mg_fx", "usdjpy", "JPY=X", "USD/JPY", "%"},
        {"mg_fx", "eurusd", "EURUSD=X", "EUR/USD", "%"},
        {"mg_fx", "gbpusd", "GBPUSD=X", "GBP/USD", "%"},
        {"mg_fx", "usdcny", "CNY=X", "USD/CNY", "%"},
        {"mg_fx", "eurjpy", "EURJPY=X", "EUR/JPY", "%"},
        {"mg_fx", "gbpjpy", "GBPJPY=X", "GBP/JPY", "%"},
        {"mg_fx", "usdchf", "CHF=X", "USD/CHF", "%"},
        {"mg_fx", "audusd", "AUDUSD=X", "AUD/USD", "%"},
        {"mg_fx", "usdcad", "CAD=X", "USD/CAD", "%"},
        {"mg_fx", "usdhkd", "HKD=X", "USD/HKD", "%"},
        {"mg_fx", "dxy", "DX-Y.NYB", "m_dxy", "%"},
        {"mg_com", "gold", "GC=F", "m_gold", "%"},
        {"mg_com", "silver", "SI=F", "m_silver", "%"},
        {"mg_com", "wti", "CL=F", "m_wti", "%"},
        {"mg_com", "brent", "BZ=F", "m_brent", "%"},
        {"mg_com", "natgas", "NG=F", "m_natgas", "%"},
        {"mg_com", "copper", "HG=F", "m_copper", "%"},
        {"mg_cry", "btc", "BTC-USD", "Bitcoin", "%"},
        {"mg_cry", "eth", "ETH-USD", "Ether", "%"},
    };
    static final String[] MARKET_GROUPS = {"mg_jp", "mg_us", "mg_eu", "mg_cn", "mg_ap", "mg_am", "mg_bond", "mg_fx", "mg_com", "mg_cry"};

    // ---- sports leagues on ESPN's public scores service: {id (sport/league path), name, soccer?}
    static final String[][] LEAGUES = {
        {"soccer/eng.1", "Premier League", "1"},
        {"soccer/eng.2", "EFL Championship", "1"},
        {"soccer/sco.1", "Scottish Premiership", "1"},
        {"soccer/esp.1", "LaLiga", "1"},
        {"soccer/ger.1", "Bundesliga", "1"},
        {"soccer/ita.1", "Serie A", "1"},
        {"soccer/fra.1", "Ligue 1", "1"},
        {"soccer/ned.1", "Eredivisie", "1"},
        {"soccer/por.1", "Primeira Liga", "1"},
        {"soccer/uefa.champions", "UEFA Champions League", "1"},
        {"soccer/usa.1", "MLS", "1"},
        {"soccer/mex.1", "Liga MX", "1"},
        {"soccer/jpn.1", "J1 League", "1"},
        {"soccer/chn.1", "Chinese Super League", "1"},
        {"football/nfl", "NFL", "0"},
        {"basketball/nba", "NBA", "0"},
        {"baseball/mlb", "MLB", "0"},
        {"hockey/nhl", "NHL", "0"},
    };

    // ---- languages: {code, own name}
    static final String[][] LANGS = {
        {"en", "English"}, {"es", "Español"}, {"fr", "Français"}, {"de", "Deutsch"}, {"it", "Italiano"},
        {"ja", "日本語"}, {"zh", "简体中文"}, {"zht", "繁體中文"},
    };

    static String[] source(String id) {
        for (String[] s : SOURCES) if (s[1].equals(id)) return s;
        return null;
    }

    static String[] market(String id) {
        for (String[] m : MARKETS) if (m[1].equals(id)) return m;
        return null;
    }

    static String[] league(String id) {
        for (String[] l : LEAGUES) if (l[0].equals(id)) return l;
        return null;
    }

    /** First-run headline sources for a language. */
    static String defaultSources(String lang) {
        switch (lang) {
            case "es": return "elpais,bbcmundo";
            case "fr": return "lemonde,franceinfo";
            case "de": return "tagesschau,spiegel";
            case "it": return "repubblica,ansa";
            case "ja": return "nhk,yahoojp";
            case "zh": return "bbczh,dwzh";
            case "zht": return "bbczht,rthk";
            default: return "bbc,cnn";
        }
    }
}
