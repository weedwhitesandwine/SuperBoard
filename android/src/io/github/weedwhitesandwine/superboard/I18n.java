package io.github.weedwhitesandwine.superboard;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** The app's words in its eight languages: en, es, fr, de, it, ja, zh (Simplified), zht (Traditional). */
final class I18n {
    private I18n() {}

    static final String[] ORDER = {"en", "es", "fr", "de", "it", "ja", "zh", "zht"};

    private static final String[][] T = {
        // key, en, es, fr, de, it, ja, zh, zht
        {"today", "Today", "Hoy", "Aujourd'hui", "Heute", "Oggi", "今日", "今天", "今天"},
        {"briefing", "Briefing", "Resumen", "L'essentiel", "Überblick", "Notizie", "ニュース", "简报", "簡報"},
        {"pictures", "Pictures", "Fotos", "Photos", "Fotos", "Foto", "写真", "照片", "相片"},
        {"humidity", "Humidity", "Humedad", "Humidité", "Feuchte", "Umidità", "湿度", "湿度", "濕度"},
        {"wind", "Wind", "Viento", "Vent", "Wind", "Vento", "風", "风", "風"},
        {"pressure", "Pressure", "Presión", "Pression", "Luftdruck", "Pressione", "気圧", "气压", "氣壓"},
        {"uv_index", "UV index", "Índice UV", "Indice UV", "UV-Index", "Indice UV", "UV指数", "紫外线", "紫外線"},
        {"sunrise", "Sunrise", "Amanecer", "Lever", "Aufgang", "Alba", "日の出", "日出", "日出"},
        {"sunset", "Sunset", "Atardecer", "Coucher", "Untergang", "Tramonto", "日の入り", "日落", "日落"},
        {"feels", "Feels %s", "Sensación %s", "Ressenti %s", "Gefühlt %s", "Percepita %s", "体感 %s", "体感 %s", "體感 %s"},
        {"hl", "H %1$s  L %2$s", "Máx %1$s  Mín %2$s", "Max %1$s  Min %2$s", "H %1$s  T %2$s", "Max %1$s  Min %2$s", "最高 %1$s  最低 %2$s", "最高 %1$s  最低 %2$s", "最高 %1$s  最低 %2$s"},
        {"next24", "Next 24 hours", "Próximas 24 horas", "Prochaines 24 heures", "Nächste 24 Stunden", "Prossime 24 ore", "これから24時間", "未来24小时", "未來24小時"},
        {"legend", "temperature · chance of rain", "temperatura · probabilidad de lluvia", "température · risque de pluie", "Temperatur · Regenrisiko", "temperatura · probabilità di pioggia", "気温・降水確率", "气温 · 降雨概率", "氣溫 · 降雨概率"},
        {"days_gone", "days gone", "días pasados", "jours passés", "Tage vorbei", "giorni passati", "日経過", "天已过", "天已過"},
        {"to_go", "to go", "quedan", "restants", "übrig", "mancanti", "日残り", "天剩余", "天剩餘"},
        {"next_match", "Next match", "Próximo partido", "Prochain match", "Nächstes Spiel", "Prossima partita", "次の試合", "下一场", "下一場"},
        {"last", "Last", "Último", "Dernier", "Zuletzt", "Ultima", "前回", "上一场", "上一場"},
        {"won", "won", "ganó", "victoire", "gewonnen", "vinto", "勝ち", "胜", "勝"},
        {"lost", "lost", "perdió", "défaite", "verloren", "perso", "負け", "负", "負"},
        {"drew", "drew", "empató", "nul", "remis", "pareggio", "引き分け", "平", "和"},
        {"home", "Home", "Local", "Domicile", "Heim", "Casa", "ホーム", "主场", "主場"},
        {"away", "Away", "Visitante", "Extérieur", "Auswärts", "Trasferta", "アウェー", "客场", "客場"},
        {"vs", "v", "vs", "c.", "gg.", "vs", "対", "对", "對"},
        {"live", "LIVE", "EN VIVO", "EN DIRECT", "LIVE", "IN DIRETTA", "試合中", "直播", "直播"},
        {"markets", "Markets", "Mercados", "Marchés", "Märkte", "Mercati", "マーケット", "市场", "市場"},
        {"past_month", "past month", "último mes", "dernier mois", "letzter Monat", "ultimo mese", "過去1か月", "近一个月", "近一個月"},
        {"updated", "Updated %s", "Actualizado %s", "Mis à jour %s", "Aktualisiert %s", "Aggiornato %s", "更新 %s", "更新于 %s", "更新於 %s"},
        {"next_holiday", "Next holiday", "Próximo festivo", "Prochain jour férié", "Nächster Feiertag", "Prossima festività", "次の祝日", "下一个假日", "下一個假日"},
        {"holiday_today", "Today: %s", "Hoy: %s", "Aujourd'hui : %s", "Heute: %s", "Oggi: %s", "今日: %s", "今天：%s", "今天：%s"},
        {"no_photos", "Put your photos in MyStyle › Plugins › SuperBoard › Pictures", "Pon tus fotos en MyStyle › Plugins › SuperBoard › Pictures", "Placez vos photos dans MyStyle › Plugins › SuperBoard › Pictures", "Lege deine Fotos in MyStyle › Plugins › SuperBoard › Pictures", "Metti le tue foto in MyStyle › Plugins › SuperBoard › Pictures", "写真を MyStyle › Plugins › SuperBoard › Pictures に入れてください", "请把照片放进 MyStyle › Plugins › SuperBoard › Pictures", "請把相片放進 MyStyle › Plugins › SuperBoard › Pictures"},
        {"no_city", "Choose your city in Settings", "Elige tu ciudad en Ajustes", "Choisissez votre ville dans Réglages", "Wähle deine Stadt in den Einstellungen", "Scegli la tua città nelle Impostazioni", "設定で都市を選んでください", "请在设置中选择城市", "請在設定中選擇城市"},
        {"loading", "Loading…", "Cargando…", "Chargement…", "Wird geladen…", "Caricamento…", "読み込み中…", "加载中…", "載入中…"},
        {"low_battery", "%d%% · battery low, the tablet will sleep as usual", "%d%% · batería baja, la tableta se suspenderá como siempre", "%d%% · batterie faible, la tablette se mettra en veille comme d'habitude", "%d%% · Akku schwach, das Tablet schläft wie gewohnt ein", "%d%% · batteria scarica, il tablet andrà in standby come di consueto", "%d%% · 電池残量が少ないため、通常どおりスリープします", "%d%% · 电量低，平板将照常休眠", "%d%% · 電量低，平板將照常休眠"},
        {"offline", "No connection since %s", "Sin conexión desde %s", "Pas de connexion depuis %s", "Keine Verbindung seit %s", "Nessuna connessione dalle %s", "%s から接続なし", "自 %s 起无网络", "自 %s 起無網絡"},
        {"rain_pct", "%s%% rain", "%s%% lluvia", "%s%% pluie", "%s%% Regen", "%s%% pioggia", "降水 %s%%", "降雨 %s%%", "降雨 %s%%"},
        {"week_n", "Week %s", "Semana %s", "Semaine %s", "KW %s", "Settimana %s", "第%s週", "第%s周", "第%s週"},
        {"settings", "Settings", "Ajustes", "Réglages", "Einstellungen", "Impostazioni", "設定", "设置", "設定"},
        {"refresh", "Refresh", "Actualizar", "Actualiser", "Aktualisieren", "Aggiorna", "更新", "刷新", "重新整理"},
        {"close", "Close", "Cerrar", "Fermer", "Schließen", "Chiudi", "閉じる", "关闭", "關閉"},
        {"swipe_hint", "Swipe left or right for the other pages", "Desliza para ver las otras páginas", "Balayez pour les autres pages", "Wische für die anderen Seiten", "Scorri per le altre pagine", "左右にスワイプで他のページへ", "左右滑动查看其他页面", "左右滑動查看其他頁面"},
        {"uv_low", "low", "bajo", "faible", "niedrig", "basso", "弱い", "低", "低"},
        {"uv_mod", "moderate", "moderado", "modéré", "mäßig", "moderato", "中程度", "中等", "中等"},
        {"uv_high", "high", "alto", "élevé", "hoch", "alto", "強い", "高", "高"},
        {"uv_vhigh", "very high", "muy alto", "très élevé", "sehr hoch", "molto alto", "非常に強い", "很高", "很高"},
        {"uv_ext", "extreme", "extremo", "extrême", "extrem", "estremo", "極端に強い", "极高", "極高"},
        {"wx_clear", "Clear", "Despejado", "Dégagé", "Klar", "Sereno", "快晴", "晴", "晴"},
        {"wx_mclear", "Mostly clear", "Mayormente despejado", "Plutôt dégagé", "Überwiegend klar", "Quasi sereno", "晴れ", "大致晴朗", "大致晴朗"},
        {"wx_part", "Partly cloudy", "Parcialmente nublado", "Partiellement nuageux", "Teilweise bewölkt", "Parzialmente nuvoloso", "晴れ時々曇り", "多云", "多雲"},
        {"wx_cloudy", "Cloudy", "Nublado", "Nuageux", "Bewölkt", "Nuvoloso", "曇り", "阴", "陰"},
        {"wx_fog", "Fog", "Niebla", "Brouillard", "Nebel", "Nebbia", "霧", "雾", "霧"},
        {"wx_drizzle", "Drizzle", "Llovizna", "Bruine", "Nieselregen", "Pioggerella", "霧雨", "毛毛雨", "毛毛雨"},
        {"wx_fdrizzle", "Freezing drizzle", "Llovizna helada", "Bruine verglaçante", "Gefrierender Niesel", "Pioggerella gelata", "着氷性の霧雨", "冻毛毛雨", "凍毛毛雨"},
        {"wx_lrain", "Light rain", "Lluvia ligera", "Pluie faible", "Leichter Regen", "Pioggia debole", "小雨", "小雨", "小雨"},
        {"wx_rain", "Rain", "Lluvia", "Pluie", "Regen", "Pioggia", "雨", "雨", "雨"},
        {"wx_hrain", "Heavy rain", "Lluvia fuerte", "Forte pluie", "Starker Regen", "Pioggia forte", "大雨", "大雨", "大雨"},
        {"wx_frain", "Freezing rain", "Lluvia helada", "Pluie verglaçante", "Eisregen", "Pioggia gelata", "着氷性の雨", "冻雨", "凍雨"},
        {"wx_lsnow", "Light snow", "Nevada ligera", "Faible neige", "Leichter Schnee", "Neve debole", "小雪", "小雪", "小雪"},
        {"wx_snow", "Snow", "Nieve", "Neige", "Schnee", "Neve", "雪", "雪", "雪"},
        {"wx_hsnow", "Heavy snow", "Nevada fuerte", "Forte neige", "Starker Schnee", "Neve forte", "大雪", "大雪", "大雪"},
        {"wx_showers", "Showers", "Chubascos", "Averses", "Schauer", "Rovesci", "にわか雨", "阵雨", "陣雨"},
        {"wx_hshowers", "Heavy showers", "Chubascos fuertes", "Fortes averses", "Starke Schauer", "Forti rovesci", "強いにわか雨", "强阵雨", "強陣雨"},
        {"wx_snshowers", "Snow showers", "Chubascos de nieve", "Averses de neige", "Schneeschauer", "Rovesci di neve", "にわか雪", "阵雪", "陣雪"},
        {"wx_storm", "Thunderstorms", "Tormentas", "Orages", "Gewitter", "Temporali", "雷雨", "雷雨", "雷雨"},
        {"m_us5", "US 5-year", "EE. UU. 5 años", "US 5 ans", "US 5 J.", "USA 5 anni", "米5年債", "美债5年", "美債5年"},
        {"m_us10", "US 10-year", "EE. UU. 10 años", "US 10 ans", "US 10 J.", "USA 10 anni", "米10年債", "美债10年", "美債10年"},
        {"m_us30", "US 30-year", "EE. UU. 30 años", "US 30 ans", "US 30 J.", "USA 30 anni", "米30年債", "美债30年", "美債30年"},
        {"m_dxy", "Dollar index", "Índice dólar", "Indice dollar", "Dollar-Index", "Indice dollaro", "ドル指数", "美元指数", "美元指數"},
        {"m_gold", "Gold", "Oro", "Or", "Gold", "Oro", "金", "黄金", "黃金"},
        {"m_silver", "Silver", "Plata", "Argent", "Silber", "Argento", "銀", "白银", "白銀"},
        {"m_wti", "WTI crude", "Crudo WTI", "Brut WTI", "Rohöl WTI", "Greggio WTI", "WTI原油", "WTI原油", "WTI原油"},
        {"m_brent", "Brent crude", "Crudo Brent", "Brut Brent", "Rohöl Brent", "Greggio Brent", "ブレント原油", "布伦特原油", "布蘭特原油"},
        {"m_natgas", "Natural gas", "Gas natural", "Gaz naturel", "Erdgas", "Gas naturale", "天然ガス", "天然气", "天然氣"},
        {"m_copper", "Copper", "Cobre", "Cuivre", "Kupfer", "Rame", "銅", "铜", "銅"},
        {"mg_jp", "Japan", "Japón", "Japon", "Japan", "Giappone", "日本", "日本", "日本"},
        {"mg_us", "United States", "Estados Unidos", "États-Unis", "USA", "Stati Uniti", "米国", "美国", "美國"},
        {"mg_eu", "Europe", "Europa", "Europe", "Europa", "Europa", "欧州", "欧洲", "歐洲"},
        {"mg_cn", "China and Hong Kong", "China y Hong Kong", "Chine et Hong Kong", "China und Hongkong", "Cina e Hong Kong", "中国・香港", "中国与香港", "中國與香港"},
        {"mg_ap", "Asia-Pacific", "Asia-Pacífico", "Asie-Pacifique", "Asien-Pazifik", "Asia-Pacifico", "アジア太平洋", "亚太", "亞太"},
        {"mg_am", "Americas", "América", "Amériques", "Amerika", "Americhe", "米州", "美洲", "美洲"},
        {"mg_bond", "Bond yields", "Rendimiento de bonos", "Taux obligataires", "Anleiherenditen", "Rendimenti", "債券利回り", "债券收益率", "債券收益率"},
        {"mg_fx", "Currencies", "Divisas", "Devises", "Währungen", "Valute", "為替", "外汇", "外匯"},
        {"mg_com", "Commodities", "Materias primas", "Matières premières", "Rohstoffe", "Materie prime", "商品", "大宗商品", "大宗商品"},
        {"mg_cry", "Crypto", "Cripto", "Crypto", "Krypto", "Cripto", "暗号資産", "加密货币", "加密貨幣"},
        {"g_world", "World", "Mundo", "Monde", "Welt", "Mondo", "世界", "国际", "國際"},
        {"g_na", "North America", "Norteamérica", "Amérique du Nord", "Nordamerika", "Nord America", "北米", "北美", "北美"},
        {"g_uk", "UK and Ireland", "Reino Unido e Irlanda", "Royaume-Uni et Irlande", "Großbritannien und Irland", "Regno Unito e Irlanda", "英国・アイルランド", "英国与爱尔兰", "英國與愛爾蘭"},
        {"g_eu", "Europe (English)", "Europa (en inglés)", "Europe (en anglais)", "Europa (Englisch)", "Europa (in inglese)", "欧州（英語）", "欧洲（英文）", "歐洲（英文）"},
        {"g_es", "Spanish", "Español", "Espagnol", "Spanisch", "Spagnolo", "スペイン語", "西班牙语", "西班牙語"},
        {"g_fr", "French", "Francés", "Français", "Französisch", "Francese", "フランス語", "法语", "法語"},
        {"g_de", "German", "Alemán", "Allemand", "Deutsch", "Tedesco", "ドイツ語", "德语", "德語"},
        {"g_it", "Italian", "Italiano", "Italien", "Italienisch", "Italiano", "イタリア語", "意大利语", "意大利語"},
        {"g_zh", "Chinese", "Chino", "Chinois", "Chinesisch", "Cinese", "中国語", "中文", "中文"},
        {"g_ja", "Japan", "Japón", "Japon", "Japan", "Giappone", "日本", "日本", "日本"},
        {"g_ap", "Asia-Pacific", "Asia-Pacífico", "Asie-Pacifique", "Asien-Pazifik", "Asia-Pacifico", "アジア太平洋", "亚太", "亞太"},
        {"done", "Done", "Listo", "OK", "Fertig", "Fatto", "完了", "完成", "完成"},
        {"back", "‹ Back", "‹ Atrás", "‹ Retour", "‹ Zurück", "‹ Indietro", "‹ 戻る", "‹ 返回", "‹ 返回"},
        {"language", "Language", "Idioma", "Langue", "Sprache", "Lingua", "言語", "语言", "語言"},
        {"city", "Weather city", "Ciudad del tiempo", "Ville météo", "Wetter-Ort", "Città meteo", "天気の都市", "天气城市", "天氣城市"},
        {"search", "Search", "Buscar", "Chercher", "Suchen", "Cerca", "検索", "搜索", "搜尋"},
        {"city_none", "No city chosen yet", "Aún no hay ciudad", "Aucune ville choisie", "Noch keine Stadt gewählt", "Nessuna città scelta", "未選択", "尚未选择城市", "尚未選擇城市"},
        {"city_hint", "Type a city name", "Escribe una ciudad", "Tapez une ville", "Stadtname eingeben", "Scrivi una città", "都市名を入力", "输入城市名", "輸入城市名"},
        {"no_results", "Nothing found", "Sin resultados", "Aucun résultat", "Nichts gefunden", "Nessun risultato", "見つかりません", "未找到", "未找到"},
        {"orient", "Screen", "Pantalla", "Écran", "Bildschirm", "Schermo", "画面の向き", "屏幕方向", "螢幕方向"},
        {"landscape", "Landscape", "Horizontal", "Paysage", "Querformat", "Orizzontale", "横向き", "横屏", "橫向"},
        {"portrait", "Portrait", "Vertical", "Portrait", "Hochformat", "Verticale", "縦向き", "竖屏", "直向"},
        {"card_title", "Black card", "Tarjeta negra", "Carte noire", "Schwarze Karte", "Scheda nera", "黒いカード", "黑色卡片", "黑色卡片"},
        {"quote", "Quote of the day", "Frase del día", "Citation du jour", "Zitat des Tages", "Citazione del giorno", "今日の名言", "每日名言", "每日名言"},
        {"quote_note", "A new quote each day, in English, from ZenQuotes.", "Una cita nueva cada día, en inglés, de ZenQuotes.", "Une nouvelle citation chaque jour, en anglais, de ZenQuotes.", "Jeden Tag ein neues Zitat, auf Englisch, von ZenQuotes.", "Una nuova citazione ogni giorno, in inglese, da ZenQuotes.", "毎日新しい名言（英語）。提供：ZenQuotes", "每天一句新名言（英文），来自 ZenQuotes。", "每天一句新名言（英文），來自 ZenQuotes。"},
        {"timezone", "Time zone", "Zona horaria", "Fuseau horaire", "Zeitzone", "Fuso orario", "タイムゾーン", "时区", "時區"},
        {"tz_device", "The tablet's own setting", "La de la tableta", "Celui de la tablette", "Wie das Tablet", "Quello del tablet", "タブレットの設定", "平板自身的设置", "平板本身的設定"},
        {"tz_city", "The weather city's (%s)", "La de la ciudad (%s)", "Celui de la ville (%s)", "Wie der Ort (%s)", "Quello della città (%s)", "天気の都市 (%s)", "天气城市的 (%s)", "天氣城市的 (%s)"},
        {"tz_choose", "Choose from the list…", "Elegir de la lista…", "Choisir dans la liste…", "Aus der Liste wählen…", "Scegli dall'elenco…", "一覧から選ぶ…", "从列表中选择…", "從列表中選擇…"},
        {"tz_filter", "Type to filter", "Escribe para filtrar", "Tapez pour filtrer", "Zum Filtern tippen", "Scrivi per filtrare", "入力して絞り込み", "输入以筛选", "輸入以篩選"},
        {"units", "Units and clock", "Unidades y reloj", "Unités et horloge", "Einheiten und Uhr", "Unità e orologio", "単位と時計", "单位和时钟", "單位和時鐘"},
        {"h24", "24-hour", "24 horas", "24 h", "24 Std.", "24 ore", "24時間", "24小时", "24小時"},
        {"h12", "12-hour", "12 horas", "12 h", "12 Std.", "12 ore", "12時間", "12小时", "12小時"},
        {"team", "Your team", "Tu equipo", "Votre équipe", "Dein Team", "La tua squadra", "応援チーム", "你的球队", "你的球隊"},
        {"choose_league", "Choose a league", "Elige una liga", "Choisissez une ligue", "Liga wählen", "Scegli un campionato", "リーグを選ぶ", "选择联赛", "選擇聯賽"},
        {"choose_team", "Choose a team", "Elige un equipo", "Choisissez une équipe", "Team wählen", "Scegli una squadra", "チームを選ぶ", "选择球队", "選擇球隊"},
        {"no_team", "No team", "Ningún equipo", "Aucune équipe", "Kein Team", "Nessuna squadra", "なし", "不显示", "不顯示"},
        {"markets_n", "%s chosen", "%s elegidos", "%s choisis", "%s gewählt", "%s scelti", "%s件選択", "已选 %s 个", "已選 %s 個"},
        {"markets_note", "Prices from Yahoo Finance. Up to 10 fit on the Briefing page.", "Precios de Yahoo Finance. Caben hasta 10.", "Cours de Yahoo Finance. Jusqu'à 10 tiennent sur la page.", "Kurse von Yahoo Finance. Bis zu 10 passen auf die Seite.", "Prezzi da Yahoo Finance. Ne entrano fino a 10.", "価格は Yahoo Finance。ニュースページには最大10件。", "价格来自 Yahoo Finance，最多显示10个。", "價格來自 Yahoo Finance，最多顯示10個。"},
        {"news", "Headlines", "Titulares", "Titres", "Schlagzeilen", "Titoli", "見出し", "新闻标题", "新聞標題"},
        {"news_note", "Tick any mix; their headlines take turns.", "Marca los que quieras; se alternan.", "Cochez-en autant que vous voulez ; ils alternent.", "Beliebig viele wählen; sie wechseln sich ab.", "Scegli quanti vuoi; si alternano.", "好きなだけ選べます。交互に表示します。", "可任意勾选，标题轮流显示。", "可任意勾選，標題輪流顯示。"},
        {"links", "Show articles as links", "Mostrar los artículos como enlaces", "Afficher les articles comme liens", "Artikel als Links zeigen", "Mostra gli articoli come link", "記事をリンクにする", "将文章显示为链接", "將文章顯示為連結"},
        {"links_note", "Tap a headline on the Briefing page to open it in the browser. This closes SuperBoard.", "Toca un titular en la página Resumen para abrirlo en el navegador. SuperBoard se cerrará.", "Touchez un titre de la page L'essentiel pour l'ouvrir dans le navigateur. SuperBoard se fermera.", "Tippe auf der Seite Überblick auf eine Schlagzeile, um sie im Browser zu öffnen. SuperBoard wird dabei geschlossen.", "Tocca un titolo nella pagina Notizie per aprirlo nel browser. SuperBoard si chiuderà.", "ニュースページの見出しをタップするとブラウザで開きます。SuperBoard は閉じます。", "在简报页点按标题，即可在浏览器中打开。SuperBoard 会随之关闭。", "在簡報頁點按標題，即可在瀏覽器中開啟。SuperBoard 會隨之關閉。"},
        {"no_browser", "There's no browser on this tablet to open it with.", "No hay ningún navegador en esta tableta para abrirlo.", "Aucun navigateur sur cette tablette pour l'ouvrir.", "Auf diesem Tablet gibt es keinen Browser zum Öffnen.", "Su questo tablet non c'è un browser per aprirlo.", "この端末には開くためのブラウザがありません。", "本机没有可用来打开它的浏览器。", "本機沒有可用來開啟它的瀏覽器。"},
        {"show", "What's on screen", "Qué se muestra", "Affichage", "Was angezeigt wird", "Cosa mostrare", "表示する内容", "显示内容", "顯示內容"},
        {"only_today", "Today only", "Solo Hoy", "Aujourd'hui seulement", "Nur Heute", "Solo Oggi", "今日のみ", "仅今天", "僅今天"},
        {"only_briefing", "Briefing only", "Solo Resumen", "L'essentiel seulement", "Nur Überblick", "Solo Notizie", "ニュースのみ", "仅简报", "僅簡報"},
        {"turns", "Take turns: Today and Briefing", "Alternar: Hoy y Resumen", "En alternance : Aujourd'hui et L'essentiel", "Abwechselnd: Heute und Überblick", "Alternare: Oggi e Notizie", "今日とニュースを交互に", "轮流显示：今天与简报", "輪流顯示：今天與簡報"},
        {"swap_every", "swap every", "cambiar cada", "changer toutes les", "wechseln alle", "cambia ogni", "切り替え間隔", "切换间隔", "切換間隔"},
        {"only_pictures", "Pictures only (slideshow)", "Solo fotos (presentación)", "Photos seulement (diaporama)", "Nur Fotos (Diashow)", "Solo foto (presentazione)", "写真のみ（スライドショー）", "仅照片（幻灯片）", "僅相片（幻燈片）"},
        {"can_swipe", "You can always swipe to the other pages by hand.", "Siempre puedes deslizar a las otras páginas.", "Vous pouvez toujours balayer vers les autres pages.", "Du kannst jederzeit zu den anderen Seiten wischen.", "Puoi sempre scorrere alle altre pagine.", "手動でいつでも他のページへスワイプできます。", "随时可以手动滑到其他页面。", "隨時可以手動滑到其他頁面。"},
        {"update_every", "Update every", "Actualizar cada", "Mettre à jour toutes les", "Aktualisieren alle", "Aggiorna ogni", "更新間隔", "更新间隔", "更新間隔"},
        {"photo_for", "Each photo shows for", "Cada foto se muestra", "Chaque photo s'affiche", "Jedes Foto bleibt", "Ogni foto resta", "写真の表示時間", "每张照片显示", "每張相片顯示"},
        {"one_photo", "One photo only", "Una sola foto", "Une seule photo", "Nur ein Foto", "Una sola foto", "1枚だけ", "只显示一张", "只顯示一張"},
        {"pick_photo", "Choose the photo", "Elegir la foto", "Choisir la photo", "Foto wählen", "Scegli la foto", "写真を選ぶ", "选择照片", "選擇相片"},
        {"clock_tag", "Show the clock on photos", "Mostrar el reloj en las fotos", "Afficher l'heure sur les photos", "Uhr auf Fotos zeigen", "Mostra l'ora sulle foto", "写真に時計を表示", "在照片上显示时钟", "在相片上顯示時鐘"},
        {"photos_from", "Photos come from", "Las fotos vienen de", "Les photos viennent de", "Fotos kommen aus", "Le foto vengono da", "写真の場所", "照片来源", "相片來源"},
        {"own_folder", "SuperBoard's own folder", "La carpeta de SuperBoard", "Le dossier de SuperBoard", "SuperBoards eigener Ordner", "La cartella di SuperBoard", "SuperBoard のフォルダ", "SuperBoard 自己的文件夹", "SuperBoard 自己的資料夾"},
        {"now_from", "Now: %s", "Ahora: %s", "Actuellement : %s", "Jetzt: %s", "Ora: %s", "現在:%s", "当前:%s", "目前:%s"},
        {"choose_folder", "Choose a folder", "Elegir una carpeta", "Choisir un dossier", "Ordner wählen", "Scegli una cartella", "フォルダを選ぶ", "选择文件夹", "選擇資料夾"},
        {"use_folder", "Use this folder", "Usar esta carpeta", "Utiliser ce dossier", "Diesen Ordner verwenden", "Usa questa cartella", "このフォルダを使う", "使用此文件夹", "使用此資料夾"},
        {"up", "Up one level", "Subir un nivel", "Remonter d'un niveau", "Eine Ebene höher", "Su di un livello", "1つ上へ", "上一级", "上一層"},
        {"counting", "Counting pictures…", "Contando fotos…", "Comptage des photos…", "Bilder werden gezählt…", "Conteggio delle foto…", "写真を数えています…", "正在统计照片…", "正在計算相片…"},
        {"n_pics", "%d pictures here, subfolders included", "%d fotos aquí, con subcarpetas", "%d photos ici, sous-dossiers compris", "%d Bilder hier, mit Unterordnern", "%d foto qui, sottocartelle comprese", "写真 %d 枚(サブフォルダを含む)", "此处有 %d 张照片(含子文件夹)", "此處有 %d 張相片(含子資料夾)"},
        {"no_photos_in", "No photos in %s", "No hay fotos en %s", "Aucune photo dans %s", "Keine Fotos in %s", "Nessuna foto in %s", "%s に写真がありません", "%s 中没有照片", "%s 中沒有相片"},
        {"first_n", "Showing the first %1$d of %2$d photos. For one further down, choose a smaller folder under Photos come from.", "Se muestran las primeras %1$d de %2$d fotos. Para otra más abajo, elige una carpeta más pequeña en Las fotos vienen de.", "Les %1$d premières photos sur %2$d sont affichées. Pour une autre plus bas, choisissez un dossier plus petit sous Les photos viennent de.", "Die ersten %1$d von %2$d Fotos werden gezeigt. Für ein weiter unten liegendes wähle unter Fotos kommen aus einen kleineren Ordner.", "Sono mostrate le prime %1$d foto su %2$d. Per una più in basso, scegli una cartella più piccola in Le foto vengono da.", "%2$d 枚のうち最初の %1$d 枚を表示しています。ほかの写真は「写真の場所」で小さなフォルダを選んでください。", "显示 %2$d 张中的前 %1$d 张。要选更靠后的照片,请在“照片来源”中选择更小的文件夹。", "顯示 %2$d 張中的前 %1$d 張。要選更後面的相片,請在「相片來源」中選擇較小的資料夾。"},
        {"no_connection", "Couldn't connect. Check the Wi-Fi and try again.", "No se pudo conectar. Revisa el Wi-Fi e inténtalo de nuevo.", "Connexion impossible. Vérifiez le Wi-Fi et réessayez.", "Keine Verbindung. Prüfe das WLAN und versuche es noch einmal.", "Impossibile connettersi. Controlla il Wi-Fi e riprova.", "接続できません。Wi-Fi を確認して、もう一度お試しください。", "无法连接。请检查 Wi-Fi 后重试。", "無法連線。請檢查 Wi-Fi 後再試一次。"},
        {"no_sources", "No headline sources chosen: tick some in Settings", "No hay fuentes de titulares: marca algunas en Ajustes", "Aucune source de titres : cochez-en dans Réglages", "Keine Nachrichtenquellen gewählt: wähle welche in den Einstellungen", "Nessuna fonte di titoli: selezionane alcune in Impostazioni", "見出しの配信元が選ばれていません。設定で選んでください", "未选择新闻来源:请在设置中勾选", "未選擇新聞來源:請在設定中勾選"},
        {"tablet", "Tablet", "Tableta", "Tablette", "Tablet", "Tablet", "本体", "本机", "本機"},
        {"sd_card", "SD card", "Tarjeta SD", "Carte SD", "SD-Karte", "Scheda SD", "SDカード", "SD 卡", "SD 卡"},
        {"min", "%s min", "%s min", "%s min", "%s Min.", "%s min", "%s分", "%s分钟", "%s分鐘"},
        {"hour", "1 hour", "1 hora", "1 heure", "1 Std.", "1 ora", "1時間", "1小时", "1小時"},
        {"hours", "%s hours", "%s horas", "%s heures", "%s Std.", "%s ore", "%s時間", "%s小时", "%s小時"},
        {"sec", "%s s", "%s s", "%s s", "%s s", "%s s", "%s秒", "%s秒", "%s秒"},
        {"storage", "SuperBoard needs permission to read your photos.", "SuperBoard necesita permiso para leer tus fotos.", "SuperBoard a besoin d'accéder à vos photos.", "SuperBoard braucht Zugriff auf deine Fotos.", "SuperBoard ha bisogno del permesso per leggere le foto.", "写真を読むための許可が必要です。", "SuperBoard 需要读取照片的权限。", "SuperBoard 需要讀取相片的權限。"},
        // calendars (1.2.0)
        {"agenda", "Agenda", "Agenda", "Agenda", "Termine", "Agenda", "予定", "日程", "日程"},
        {"calendars", "Calendars", "Calendarios", "Calendriers", "Kalender", "Calendari", "カレンダー", "日历", "日曆"},
        {"calendar", "Calendar", "Calendario", "Calendrier", "Kalender", "Calendario", "カレンダー", "日历", "日曆"},
        {"add_cal", "Add a calendar", "Añadir un calendario", "Ajouter un calendrier", "Kalender hinzufügen", "Aggiungi un calendario", "カレンダーを追加", "添加日历", "新增日曆"},
        {"cal_none", "Show your Google, iCloud, Outlook or Proton calendar on a new Agenda page.", "Muestra tu calendario de Google, iCloud, Outlook o Proton en una nueva página Agenda.", "Affichez votre calendrier Google, iCloud, Outlook ou Proton sur une nouvelle page Agenda.", "Zeige deinen Google-, iCloud-, Outlook- oder Proton-Kalender auf einer neuen Seite Termine.", "Mostra il tuo calendario Google, iCloud, Outlook o Proton in una nuova pagina Agenda.", "Google・iCloud・Outlook・Proton のカレンダーを新しい「予定」ページに表示します。", "在新的“日程”页面显示你的 Google、iCloud、Outlook 或 Proton 日历。", "在新的「日程」頁面顯示你的 Google、iCloud、Outlook 或 Proton 日曆。"},
        {"cal_status", "Coming up: %1$s · read at %2$s", "Próximamente: %1$s · leído a las %2$s", "À venir : %1$s · lu à %2$s", "Demnächst: %1$s · gelesen um %2$s", "In arrivo: %1$s · letto alle %2$s", "今後の予定 %1$s・%2$s に取得", "即将到来 %1$s · %2$s 读取", "即將到來 %1$s · %2$s 讀取"},
        {"cal_stale", "Couldn't read it just now; last read at %s", "No se pudo leer ahora; última lectura a las %s", "Lecture impossible ; dernière lecture à %s", "Gerade nicht lesbar; zuletzt um %s", "Non leggibile ora; ultima lettura alle %s", "今は取得できません(最終取得 %s)", "暂时无法读取;上次读取于 %s", "暫時無法讀取;上次讀取於 %s"},
        {"cal_waiting", "Read at the next update", "Se leerá en la próxima actualización", "Lu à la prochaine mise à jour", "Wird beim nächsten Aktualisieren gelesen", "Letto al prossimo aggiornamento", "次の更新で取得します", "将在下次更新时读取", "將在下次更新時讀取"},
        {"cal_mark_note", "Tap a calendar's mark to change it.", "Toca la marca de un calendario para cambiarla.", "Touchez le repère d'un calendrier pour le changer.", "Tippe auf das Zeichen eines Kalenders, um es zu ändern.", "Tocca il segno di un calendario per cambiarlo.", "マークをタップすると変わります。", "点按日历的标记即可更改。", "點按日曆的標記即可更改。"},
        {"remove", "Remove", "Quitar", "Retirer", "Entfernen", "Rimuovi", "削除", "移除", "移除"},
        {"remove_q", "Remove?", "¿Quitar?", "Retirer ?", "Entfernen?", "Rimuovere?", "削除しますか?", "确定移除?", "確定移除?"},
        {"up_next", "Up next", "Próximo", "À venir", "Als Nächstes", "Prossimo", "次の予定", "接下来", "接下來"},
        {"upnext_note", "Your next three events, from your calendars.", "Tus tres próximos eventos, de tus calendarios.", "Vos trois prochains événements, depuis vos calendriers.", "Deine nächsten drei Termine aus deinen Kalendern.", "I tuoi prossimi tre eventi, dai tuoi calendari.", "カレンダーの次の3件を表示します。", "显示日历中接下来的三项。", "顯示日曆中接下來的三項。"},
        {"upnext_needs", "Add a calendar first, under Calendars.", "Primero añade un calendario en Calendarios.", "Ajoutez d'abord un calendrier sous Calendriers.", "Füge zuerst unter Kalender einen Kalender hinzu.", "Prima aggiungi un calendario in Calendari.", "先に「カレンダー」で追加してください。", "请先在“日历”中添加日历。", "請先在「日曆」中新增日曆。"},
        {"only_agenda", "Agenda only", "Solo Agenda", "Agenda seulement", "Nur Termine", "Solo Agenda", "予定のみ", "仅日程", "僅日程"},
        {"turns3", "Take turns: Today, Agenda and Briefing", "Alternar: Hoy, Agenda y Resumen", "En alternance : Aujourd'hui, Agenda et L'essentiel", "Abwechselnd: Heute, Termine und Überblick", "Alternare: Oggi, Agenda e Notizie", "今日・予定・ニュースを交互に", "轮流显示:今天、日程与简报", "輪流顯示:今天、日程與簡報"},
        {"now_until", "Now · until %s", "Ahora · hasta las %s", "En cours · jusqu'à %s", "Jetzt · bis %s", "Ora · fino alle %s", "進行中・%s まで", "进行中 · 至 %s", "進行中 · 至 %s"},
        {"next_in", "Next · in %s", "Próximo · en %s", "Prochain · dans %s", "Als Nächstes · in %s", "Prossimo · tra %s", "次・%s 後", "下一项 · %s后", "下一項 · %s後"},
        {"next_on", "Next · %s", "Próximo · %s", "Prochain · %s", "Als Nächstes · %s", "Prossimo · %s", "次・%s", "下一项 · %s", "下一項 · %s"},
        {"today_allday", "Today · all day", "Hoy · todo el día", "Aujourd'hui · toute la journée", "Heute · ganztägig", "Oggi · tutto il giorno", "今日・終日", "今天 · 全天", "今天 · 全天"},
        {"in_min", "%d min", "%d min", "%d min", "%d Min.", "%d min", "%d分", "%d分钟", "%d分鐘"},
        {"in_h", "%d h", "%d h", "%d h", "%d Std.", "%d h", "%d時間", "%d小时", "%d小時"},
        {"in_hm", "%1$d h %2$d min", "%1$d h %2$d min", "%1$d h %2$d min", "%1$d Std. %2$d Min.", "%1$d h %2$d min", "%1$d時間%2$d分", "%1$d小时%2$d分钟", "%1$d小時%2$d分鐘"},
        {"tomorrow", "Tomorrow", "Mañana", "Demain", "Morgen", "Domani", "明日", "明天", "明天"},
        {"until_d", "until %s", "hasta el %s", "jusqu'au %s", "bis %s", "fino al %s", "%s まで", "至 %s", "至 %s"},
        {"all_day", "All day", "Todo el día", "Journée", "Ganztägig", "Tutto il giorno", "終日", "全天", "全天"},
        {"then", "Then %s", "Después: %s", "Ensuite : %s", "Danach: %s", "Poi: %s", "続いて %s", "接着:%s", "接著:%s"},
        {"then_word", "Then", "Después", "Ensuite", "Danach", "Poi", "続いて", "接着", "接著"},
        {"at_time", "%1$s at %2$s", "%1$s a las %2$s", "%1$s à %2$s", "%1$s um %2$s", "%1$s alle %2$s", "%2$s %1$s", "%2$s %1$s", "%2$s %1$s"},
        {"nothing_soon", "Nothing in the next six weeks", "Nada en las próximas seis semanas", "Rien dans les six prochaines semaines", "Nichts in den nächsten sechs Wochen", "Niente nelle prossime sei settimane", "6週間先まで予定なし", "未来六周没有安排", "未來六週沒有安排"},
        {"nothing_today", "Nothing today", "Nada hoy", "Rien aujourd'hui", "Heute nichts", "Niente oggi", "今日の予定なし", "今天没有安排", "今天沒有安排"},
        {"n_events", "%d events", "%d eventos", "%d événements", "%d Termine", "%d eventi", "%d件", "%d 项", "%d 項"},
        {"one_event", "1 event", "1 evento", "1 événement", "1 Termin", "1 evento", "1件", "1 项", "1 項"},
        {"left_today", "%d still to come", "faltan %d", "encore %d", "noch %d", "ancora %d", "残り%d件", "还有 %d 项", "還有 %d 項"},
        {"coming_up", "Coming up", "Próximamente", "À venir", "Demnächst", "In arrivo", "今後の予定", "即将到来", "即將到來"},
        {"four_weeks", "Next four weeks", "Próximas cuatro semanas", "Quatre prochaines semaines", "Nächste vier Wochen", "Prossime quattro settimane", "これから4週間", "未来四周", "未來四週"},
        {"holiday", "Holiday", "Festivo", "Férié", "Feiertag", "Festivo", "祝日", "假日", "假日"},
        {"n_more", "+%d more", "y %d más", "+%d autres", "+%d weitere", "+%d altri", "ほか%d件", "另有 %d 项", "另有 %d 項"},
        {"scan_qr", "Scan this with your phone's camera. The phone must be on the same Wi-Fi as this tablet.", "Escanéalo con la cámara del móvil. El móvil debe estar en la misma Wi-Fi que esta tableta.", "Scannez ceci avec l'appareil photo du téléphone. Il doit être sur le même Wi-Fi que cette tablette.", "Scanne das mit der Handykamera. Das Handy muss im selben WLAN sein wie dieses Tablet.", "Inquadralo con la fotocamera del telefono. Il telefono deve essere sulla stessa Wi-Fi del tablet.", "スマホのカメラで読み取ってください。スマホはこのタブレットと同じWi-Fiに接続してください。", "用手机相机扫描。手机须与本平板连接同一 Wi-Fi。", "用手機相機掃描。手機須與本平板連接同一 Wi-Fi。"},
        {"or_open", "or type this into any phone or computer at home", "o escribe esto en cualquier móvil u ordenador de casa", "ou tapez ceci sur un téléphone ou ordinateur de la maison", "oder gib das auf einem Handy oder Computer zu Hause ein", "oppure digitalo su un telefono o computer di casa", "または家のスマホやパソコンでこのアドレスを開く", "或在家中的手机或电脑上输入此地址", "或在家中的手機或電腦上輸入此網址"},
        {"waiting", "Waiting… this closes by itself in 10 minutes.", "Esperando… se cierra solo en 10 minutos.", "En attente… se ferme tout seul dans 10 minutes.", "Wartet… schließt sich nach 10 Minuten von selbst.", "In attesa… si chiude da solo tra 10 minuti.", "待機中…10分後に自動で閉じます。", "等待中……10 分钟后自动关闭。", "等待中……10 分鐘後自動關閉。"},
        {"closed", "Closed. Go back and tap Add a calendar again.", "Cerrado. Vuelve y toca Añadir un calendario otra vez.", "Fermé. Revenez et touchez à nouveau Ajouter un calendrier.", "Geschlossen. Geh zurück und tippe erneut auf Kalender hinzufügen.", "Chiuso. Torna indietro e tocca di nuovo Aggiungi un calendario.", "閉じました。戻って「カレンダーを追加」をもう一度タップしてください。", "已关闭。请返回并再次点按“添加日历”。", "已關閉。請返回並再次點按「新增日曆」。"},
        {"no_wifi", "Connect the tablet to Wi-Fi first.", "Conecta primero la tableta a la Wi-Fi.", "Connectez d'abord la tablette au Wi-Fi.", "Verbinde das Tablet zuerst mit dem WLAN.", "Collega prima il tablet alla Wi-Fi.", "先にタブレットをWi-Fiに接続してください。", "请先将平板连接到 Wi-Fi。", "請先將平板連接到 Wi-Fi。"},
        {"added", "Added %1$s: %2$s in the next six weeks.", "Añadido %1$s: %2$s en las próximas seis semanas.", "%1$s ajouté : %2$s dans les six prochaines semaines.", "%1$s hinzugefügt: %2$s in den nächsten sechs Wochen.", "Aggiunto %1$s: %2$s nelle prossime sei settimane.", "%1$s を追加しました(6週間で%2$s)。", "已添加 %1$s:未来六周 %2$s。", "已新增 %1$s:未來六週 %2$s。"},
        {"checking", "Checking the address…", "Comprobando la dirección…", "Vérification de l'adresse…", "Adresse wird geprüft…", "Verifica dell'indirizzo…", "アドレスを確認中…", "正在检查地址……", "正在檢查網址……"},
        {"type_instead", "Or type the address here", "O escribe la dirección aquí", "Ou tapez l'adresse ici", "Oder gib die Adresse hier ein", "Oppure scrivi l'indirizzo qui", "またはここに入力", "或在此输入地址", "或在此輸入網址"},
        {"add", "Add", "Añadir", "Ajouter", "Hinzufügen", "Aggiungi", "追加", "添加", "新增"},
        {"where_title", "Where to find the address", "Dónde encontrar la dirección", "Où trouver l'adresse", "Wo du die Adresse findest", "Dove trovare l'indirizzo", "アドレスの見つけ方", "在哪里找到地址", "在哪裡找到網址"},
        {"where_google", "Google: calendar.google.com on a computer › Settings › your calendar › Integrate calendar › Secret address in iCal format.", "Google: calendar.google.com en un ordenador › Configuración › tu calendario › Integrar el calendario › Dirección secreta en formato iCal.", "Google : calendar.google.com sur un ordinateur › Paramètres › votre agenda › Intégrer l'agenda › Adresse secrète au format iCal.", "Google: calendar.google.com am Computer › Einstellungen › dein Kalender › Kalender integrieren › Privatadresse im iCal-Format.", "Google: calendar.google.com su un computer › Impostazioni › il tuo calendario › Integra calendario › Indirizzo segreto in formato iCal.", "Google:パソコンで calendar.google.com › 設定 › カレンダーを選択 › カレンダーの統合 › iCal 形式の非公開URL。", "Google:在电脑上打开 calendar.google.com › 设置 › 你的日历 › 集成日历 › iCal 格式的私密地址。", "Google:在電腦上開啟 calendar.google.com › 設定 › 你的日曆 › 整合日曆 › iCal 格式的私人網址。"},
        {"where_icloud", "iCloud: iPhone Calendar app › Calendars › ⓘ beside the calendar › Public Calendar › Share Link.", "iCloud: app Calendario del iPhone › Calendarios › ⓘ junto al calendario › Calendario público › Compartir enlace.", "iCloud : app Calendrier de l'iPhone › Calendriers › ⓘ à côté du calendrier › Calendrier public › Partager le lien.", "iCloud: Kalender-App auf dem iPhone › Kalender › ⓘ neben dem Kalender › Öffentlicher Kalender › Link teilen.", "iCloud: app Calendario dell'iPhone › Calendari › ⓘ accanto al calendario › Calendario pubblico › Condividi link.", "iCloud:iPhone のカレンダー › カレンダー › カレンダー横の ⓘ › 公開カレンダー › リンクを共有。", "iCloud:iPhone 日历 App › 日历 › 日历旁的 ⓘ › 公开日历 › 共享链接。", "iCloud:iPhone 行事曆 App › 行事曆 › 行事曆旁的 ⓘ › 公開行事曆 › 分享連結。"},
        {"where_outlook", "Outlook.com: Settings › Calendar › Shared calendars › Publish a calendar › Can view all details › the ICS link.", "Outlook.com: Configuración › Calendario › Calendarios compartidos › Publicar un calendario › Puede ver todos los detalles › el vínculo ICS.", "Outlook.com : Paramètres › Calendrier › Calendriers partagés › Publier un calendrier › Peut afficher tous les détails › le lien ICS.", "Outlook.com: Einstellungen › Kalender › Freigegebene Kalender › Kalender veröffentlichen › Kann alle Details anzeigen › der ICS-Link.", "Outlook.com: Impostazioni › Calendario › Calendari condivisi › Pubblica un calendario › Può visualizzare tutti i dettagli › il link ICS.", "Outlook.com:設定 › 予定表 › 共有予定表 › 予定表を公開する › すべての詳細を表示可能 › ICS リンク。", "Outlook.com:设置 › 日历 › 共享日历 › 发布日历 › 可查看所有详细信息 › ICS 链接。", "Outlook.com:設定 › 行事曆 › 共用行事曆 › 發佈行事曆 › 可以檢視所有詳細資料 › ICS 連結。"},
        {"where_proton", "Proton (paid plans): calendar.proton.me › Settings › Calendars › your calendar › Share with anyone › Create link › Full view.", "Proton (planes de pago): calendar.proton.me › Configuración › Calendarios › tu calendario › Compartir con cualquiera › Crear enlace › Vista completa.", "Proton (offres payantes) : calendar.proton.me › Paramètres › Calendriers › votre calendrier › Partager avec tout le monde › Créer un lien › Vue complète.", "Proton (Bezahltarife): calendar.proton.me › Einstellungen › Kalender › dein Kalender › Mit allen teilen › Link erstellen › Vollansicht.", "Proton (piani a pagamento): calendar.proton.me › Impostazioni › Calendari › il tuo calendario › Condividi con chiunque › Crea link › Vista completa.", "Proton(有料プラン):calendar.proton.me › 設定 › カレンダー › カレンダーを選択 › 誰とでも共有 › リンクを作成 › 完全表示。", "Proton(付费方案):calendar.proton.me › 设置 › 日历 › 你的日历 › 与任何人共享 › 创建链接 › 完整视图。", "Proton(付費方案):calendar.proton.me › 設定 › 日曆 › 你的日曆 › 與任何人分享 › 建立連結 › 完整檢視。"},
        {"cal_private_note", "Each of these links is not listed anywhere, but anyone who has it can read that calendar: treat it like a password. SuperBoard keeps it on this tablet only. You can switch it off or make a new one at the service at any time.", "Estos enlaces no aparecen en ningún sitio, pero quien los tenga puede leer el calendario: trátalos como una contraseña. SuperBoard solo los guarda en esta tableta. Puedes desactivarlos o crear otros en el servicio cuando quieras.", "Ces liens ne sont publiés nulle part, mais quiconque les possède peut lire le calendrier : traitez-les comme un mot de passe. SuperBoard ne les garde que sur cette tablette. Vous pouvez les désactiver ou en créer de nouveaux à tout moment.", "Diese Links sind nirgends gelistet, aber wer sie hat, kann den Kalender lesen: behandle sie wie ein Passwort. SuperBoard speichert sie nur auf diesem Tablet. Du kannst sie beim Dienst jederzeit abschalten oder neu erstellen.", "Questi link non sono elencati da nessuna parte, ma chi li ha può leggere il calendario: trattali come una password. SuperBoard li conserva solo su questo tablet. Puoi disattivarli o crearne di nuovi in qualsiasi momento.", "このリンクはどこにも公開されませんが、知っている人はカレンダーを読めます。パスワードと同じように扱ってください。SuperBoard はこのタブレットにだけ保存します。サービス側でいつでも無効化・再発行できます。", "这些链接不会在任何地方列出,但拿到链接的人都能读取该日历,请像密码一样对待。SuperBoard 只把它保存在本平板上。你可随时在服务中关闭或重新生成。", "這些連結不會在任何地方列出,但拿到連結的人都能讀取該日曆,請像密碼一樣對待。SuperBoard 只把它保存在本平板上。你可隨時在服務中關閉或重新產生。"},
        {"err_public", "That's Google's public address, which only works when the calendar is public. Use the Secret address in iCal format instead.", "Esa es la dirección pública de Google, que solo funciona si el calendario es público. Usa la Dirección secreta en formato iCal.", "C'est l'adresse publique de Google, qui ne marche que si l'agenda est public. Utilisez plutôt l'Adresse secrète au format iCal.", "Das ist Googles öffentliche Adresse, die nur bei öffentlichen Kalendern funktioniert. Nimm stattdessen die Privatadresse im iCal-Format.", "Questo è l'indirizzo pubblico di Google, che funziona solo se il calendario è pubblico. Usa invece l'Indirizzo segreto in formato iCal.", "これは Google の公開URLで、カレンダーを公開しないと使えません。「iCal 形式の非公開URL」を使ってください。", "这是 Google 的公开地址,只有日历公开时才可用。请改用“iCal 格式的私密地址”。", "這是 Google 的公開網址,只有日曆公開時才可用。請改用「iCal 格式的私人網址」。"},
        {"err_dup", "That calendar is already added, as %s.", "Ese calendario ya está añadido, como %s.", "Ce calendrier est déjà ajouté, sous le nom %s.", "Dieser Kalender ist schon hinzugefügt, als %s.", "Questo calendario è già aggiunto, come %s.", "このカレンダーは「%s」として追加済みです。", "该日历已添加,名称为 %s。", "此日曆已新增,名稱為 %s。"},
        {"err_http", "The address answered with error %s. Check you copied all of it.", "La dirección respondió con el error %s. Comprueba que la copiaste entera.", "L'adresse a répondu par l'erreur %s. Vérifiez que vous l'avez copiée en entier.", "Die Adresse antwortete mit Fehler %s. Prüfe, ob du sie vollständig kopiert hast.", "L'indirizzo ha risposto con l'errore %s. Controlla di averlo copiato tutto.", "エラー %s が返りました。アドレスを最後までコピーしたか確認してください。", "该地址返回错误 %s。请检查是否完整复制。", "該網址傳回錯誤 %s。請檢查是否完整複製。"},
        {"err_not_ics", "That address isn't a calendar feed. Look for the link ending in .ics.", "Esa dirección no es un calendario. Busca el enlace que termina en .ics.", "Cette adresse n'est pas un flux de calendrier. Cherchez le lien qui finit par .ics.", "Diese Adresse ist kein Kalender-Feed. Suche den Link, der auf .ics endet.", "Questo indirizzo non è un calendario. Cerca il link che finisce in .ics.", "カレンダーのアドレスではありません。.ics で終わるリンクを探してください。", "该地址不是日历订阅。请找以 .ics 结尾的链接。", "該網址不是日曆訂閱。請找以 .ics 結尾的連結。"},
        {"err_bad_url", "That doesn't look like a web address.", "Eso no parece una dirección web.", "Cela ne ressemble pas à une adresse web.", "Das sieht nicht wie eine Webadresse aus.", "Non sembra un indirizzo web.", "Webアドレスではないようです。", "这看起来不像网址。", "這看起來不像網址。"},
        {"ph_title", "Add a calendar to SuperBoard", "Añadir un calendario a SuperBoard", "Ajouter un calendrier à SuperBoard", "Kalender zu SuperBoard hinzufügen", "Aggiungi un calendario a SuperBoard", "SuperBoard にカレンダーを追加", "向 SuperBoard 添加日历", "在 SuperBoard 新增日曆"},
        {"ph_sub", "It goes straight to your Supernote over your home Wi-Fi.", "Va directo a tu Supernote por la Wi-Fi de casa.", "Il va directement à votre Supernote par le Wi-Fi de la maison.", "Er geht direkt über dein WLAN zu Hause an dein Supernote.", "Arriva direttamente al tuo Supernote tramite la Wi-Fi di casa.", "家のWi-Fiで直接 Supernote に送ります。", "通过家中 Wi-Fi 直接发送到你的 Supernote。", "透過家中 Wi-Fi 直接傳送到你的 Supernote。"},
        {"ph_addr", "Calendar address (iCal)", "Dirección del calendario (iCal)", "Adresse du calendrier (iCal)", "Kalenderadresse (iCal)", "Indirizzo del calendario (iCal)", "カレンダーのアドレス(iCal)", "日历地址(iCal)", "日曆網址(iCal)"},
        {"ph_name", "Name", "Nombre", "Nom", "Name", "Nome", "名前", "名称", "名稱"},
        {"ph_name_hint", "Leave empty to use the calendar's own", "Déjalo vacío para usar el del calendario", "Laissez vide pour garder celui du calendrier", "Leer lassen für den Namen des Kalenders", "Lascia vuoto per usare quello del calendario", "空欄ならカレンダーの名前を使います", "留空则使用日历自己的名称", "留空則使用日曆自己的名稱"},
        {"ph_mark", "Mark", "Marca", "Repère", "Zeichen", "Segno", "マーク", "标记", "標記"},
        {"ph_send", "Send to tablet", "Enviar a la tableta", "Envoyer à la tablette", "Ans Tablet senden", "Invia al tablet", "タブレットに送る", "发送到平板", "傳送到平板"},
        {"ph_help", "Where do I find the address?", "¿Dónde encuentro la dirección?", "Où trouver l'adresse ?", "Wo finde ich die Adresse?", "Dove trovo l'indirizzo?", "アドレスはどこ?", "在哪里找到地址?", "在哪裡找到網址?"},
        {"mark_solid", "Solid", "Lleno", "Plein", "Gefüllt", "Pieno", "塗り", "实心", "實心"},
        {"mark_outline", "Outline", "Contorno", "Contour", "Umriss", "Contorno", "枠", "空心", "空心"},
        {"mark_stripes", "Stripes", "Rayas", "Rayures", "Streifen", "Righe", "斜線", "条纹", "條紋"},
    };

    private static final Map<String, String[]> MAP = new HashMap<>();
    static {
        for (String[] r : T) MAP.put(r[0], r);
    }

    static String lang = "en";

    static int col() {
        for (int i = 0; i < ORDER.length; i++) if (ORDER[i].equals(lang)) return i + 1;
        return 1;
    }

    static String t(String key) {
        String[] r = MAP.get(key);
        if (r == null) return key;
        String v = r[col()];
        return v == null || v.isEmpty() ? r[1] : v;
    }

    /** "1 event" or "3 events", in the current language. */
    static String events(int n) {
        return n == 1 ? t("one_event") : f("n_events", n);
    }

    static String f(String key, Object... args) {
        return String.format(locale(), t(key), args);
    }

    /** A market's display name: a fixed name, or an i18n key starting with m_. */
    static String market(String name) {
        return name.startsWith("m_") ? t(name) : name;
    }

    static Locale locale() {
        switch (lang) {
            case "zh": return Locale.SIMPLIFIED_CHINESE;
            case "zht": return Locale.TRADITIONAL_CHINESE;
            default: return new Locale(lang);
        }
    }

    static boolean cjk() {
        return lang.equals("ja") || lang.equals("zh") || lang.equals("zht");
    }

    /** The tablet's own language, mapped to one of ours. */
    static String fromSystem() {
        Locale l = Locale.getDefault();
        String c = l.getLanguage();
        if (c.equals("zh")) {
            String s = l.getScript(), r = l.getCountry();
            return ("Hant".equals(s) || "TW".equals(r) || "HK".equals(r) || "MO".equals(r)) ? "zht" : "zh";
        }
        for (String o : ORDER) if (o.equals(c)) return o;
        return "en";
    }
}
