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
        {"card_title", "Team or quote", "Equipo o cita", "Équipe ou citation", "Team oder Zitat", "Squadra o citazione", "チームか名言", "球队或名言", "球隊或名言"},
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
