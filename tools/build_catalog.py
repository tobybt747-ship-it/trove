#!/usr/bin/env python3
"""Builds app/src/main/assets/catalog.json from the curated entry table.

Run from the repo root:  python3 tools/build_catalog.py
"""
import json
import re
from pathlib import Path

# name, url, category, platform, tags, note, editor's pick
SCHEMA_VERSION = 2
E = [
    # ---------------------------------------------------------------- movies
    ("Vumeto", "https://vumeto.live/", "movies", "web", ["4K", "Dual audio", "Subs"], "Fast 4K player with an ad toggle and external subtitles.", True),
    ("7Movies", "https://7movies.mn/", "movies", "web", ["4K", "Dual audio", "Subs"], "Big 4K catalogue; fresh mirrors live at 7domains.fans.", True),
    ("Catflix", "https://catflix.mov/", "movies", "web", ["4K", "Subs"], "Clean 4K player with a built-in ad toggle.", True),
    ("PopcornMovies", "https://popcornmovies.st/", "movies", "web", ["4K", "Subs"], "Steady 4K library, mirror at bingebox.st.", True),
    ("Atlantic", "https://atlantic.bz/", "movies", "web", ["4K", "Dual audio", "Subs"], "Dual-audio 4K with external subs; mirror at fprime.at.", True),
    ("ShuttleTV", "https://shuttletv.pk/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio, second mirror at shuttletv.me.", False),
    ("SweetFox", "https://sweetfox.st/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; alternates at 111flix.net.", False),
    ("FlyStream", "https://flystream.net/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio, also ships Android and iOS apps.", False),
    ("CineLite", "https://cinelite.st/", "movies", "web", ["4K", "Dual audio"], "Lightweight 4K site; status updates at rentry.co/cinelite.", False),
    ("Vivarium", "https://vivarium.st/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; mirrors at sinya.st.", False),
    ("ArrowTV", "https://arrowtv.net/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; mirror at arrowthv.st.", False),
    ("Cinejoy", "https://cinejoy.pk/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio with external subtitles.", False),
    ("Movy", "https://www.movy.sx/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; mirror at racz.to.", False),
    ("MoanaTV", "https://moanatv.live/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; status at rentry.co/moanatv.", False),
    ("Reelix", "https://reelix.ac/", "movies", "web", ["4K", "Subs"], "4K with external subs; mirror at coreflix.tv.", False),
    ("RiveStream", "https://www.rivestream.app/", "movies", "web", ["4K", "Dual audio", "Subs", "Live TV"], "One app for movies, TV, K-drama and IPTV.", True),
    ("Sleepy", "https://sleepy.lat/", "movies", "web", ["4K", "Subs", "Popup-free"], "Popup and redirect free — rare for a 4K site.", True),
    ("MeowTV", "https://meowtv.ru/", "movies", "web", ["1080p", "Dual audio", "Subs"], "1080p dual audio; mirror at flickystream.mov.", False),
    ("Flixer", "https://flixer.gd/", "movies", "web", ["1080p", "Ad toggle"], "Minimal 1080p player with an ad toggle.", False),
    ("Nexa", "https://nexa.mov/", "movies", "web", ["4K", "Popup-free"], "4K, no popups, also has phone apps.", False),
    ("Ghostflix", "https://ghostflix.st/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; mirrors at redflix.ac.", False),
    ("Dulo", "https://dulo.mov/", "movies", "web", ["4K", "Subs"], "4K with external subtitles and an ad toggle.", False),
    ("Spacedom", "https://spacedom.live/", "movies", "web", ["4K", "Dual audio", "Popup-free"], "Popup-free 4K dual audio.", False),
    ("BingeBang", "https://bingebang.sx/", "movies", "web", ["4K", "Subs"], "4K external subs; status at bingebang.club.", False),
    ("Chillflix", "https://chillflix.lol/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; mirrors at toflix.co.", False),
    ("Way2Movies", "https://way2movies.vip/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio with several backup domains.", False),
    ("Watched", "https://watched.cx/", "movies", "web", ["4K", "Dual audio", "Subs"], "Popup-free 4K dual audio player.", False),
    ("Lightflix", "https://lightflix.app/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; mirror at afterdusk.app.", False),
    ("Bingr", "https://bingr.st/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; mirror at snugtv.one.", False),
    ("Reeflix", "https://reeflix.st/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; mirror list at rentry.co/reeflix.", False),
    ("M-Zone", "https://m-zone.cc/", "movies", "web", ["1080p", "Dual audio"], "Popup-free 1080p, dual audio.", False),
    ("ThugTV", "https://thugtv.st/", "movies", "web", ["4K", "Dual audio"], "4K dual audio, Telegram status channel.", False),
    ("Koddo", "https://koddo.to/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio with external subs.", False),
    ("Tonitrus", "https://tonitrus.online/", "movies", "web", ["4K", "Subs", "Popup-free"], "Popup-free 4K; live status page on site.", False),
    ("Moonflix", "https://moonflix.website/", "movies", "web", ["1080p", "Dual audio"], "1080p dual audio, popup-free.", False),
    ("Daoban", "https://daoban.lol/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio, popup-free.", False),
    ("Cinema BZ", "https://cinema.army/", "movies", "web", ["1080p", "Dual audio"], "Simple 1080p dual-audio site.", False),
    ("RIVO", "https://rivo.st/", "movies", "web", ["1080p", "Dual audio", "Popup-free"], "Popup-free 1080p dual audio.", False),
    ("TaroFlix", "https://taroflix.net/", "movies", "web", ["4K", "Dual audio"], "4K dual audio; mirror at cinetaro.to.", False),
    ("Reelby", "https://reelby.st/", "movies", "web", ["4K", "Subs", "Popup-free"], "Popup-free 4K with external subs.", False),
    ("SubZero", "https://subzero.pw/", "movies", "web", ["4K", "Dual audio", "Popup-free"], "4K dual audio, no popups.", False),
    ("Zenox", "https://zenox.lol/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; Discord status updates.", False),
    ("4Movie", "https://4movie.in/", "movies", "web", ["1080p", "Dual audio", "Subs"], "1080p dual audio with an ad toggle.", False),
    ("ZXCSTREAM", "https://zxcstream.com/", "movies", "web", ["4K", "Subs", "Popup-free"], "Popup-free 4K streaming.", False),
    ("CinemaOS", "https://cinemaos.live/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio; several fallbacks at cinemaos.tech.", False),
    ("Stellar", "https://stellar.rip/", "movies", "web", ["4K", "Subs", "Popup-free"], "Popup-free 4K with external subs.", False),
    ("Kaizoku", "https://kaizoku.site/", "movies", "web", ["4K", "Dual audio", "Popup-free"], "Popup-free 4K dual audio.", False),
    ("VidPlay", "https://vidplay.to/", "movies", "web", ["1080p", "Subs", "Popup-free"], "No popups, 1080p with external subs.", False),
    ("HiveX", "https://hivex.stream/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio with an ad toggle.", False),
    ("Willow", "https://willowmovies.com/", "movies", "web", ["1080p"], "1080p with a community 4K guide.", False),
    ("CineBros", "https://cinebros.net/", "movies", "web", ["1080p", "Dual audio", "Subs"], "1080p dual audio, popup-free.", False),
    ("Mapple", "https://mapple.fun/", "movies", "web", ["4K", "Subs"], "4K external subs, Telegram updates.", False),
    ("MovieNerds", "https://movienerds.site/", "movies", "web", ["1080p", "Dual audio", "Popup-free"], "Popup-free 1080p dual audio.", False),
    ("NOVA", "https://novahd.cc/", "movies", "web", ["1080p", "Dual audio", "Popup-free"], "Popup-free 1080p dual audio.", False),
    ("Youplex", "https://youplex.site/", "movies", "web", ["1080p", "Dual audio"], "1080p dual audio site.", False),

    # P-Stream / movie-web forks
    ("Basement", "https://basement.rest/", "movies", "web", ["4K", "Dual audio", "Subs", "Popup-free"], "P-Stream fork with configurable sources.", True),
    ("Aether", "https://aether.st/", "movies", "web", ["4K", "Dual audio", "Subs", "Popup-free"], "Popular P-Stream fork with status page and mirrors.", True),
    ("kstream", "https://kdesa.stream/", "movies", "web", ["1080p", "Dual audio", "Subs"], "Movie-web style UI, mirror at kdesa.app.", False),
    ("Cinefork", "https://cinefork.net/", "movies", "web", ["1080p", "Dual audio", "Subs", "Popup-free"], "Popup-free P-Stream fork.", False),
    ("StreamWatch", "https://streamwatch.online/", "movies", "web", ["1080p", "Subs", "Open source"], "Open-source P-Stream client.", False),

    # Dedicated-server sites
    ("Cno", "https://cno.to/", "movies", "web", ["4K", "Subs", "Popup-free"], "Single fast server, popup-free; beta at beta.cno.to.", True),
    ("LE MOVIE", "https://lemovie.site/", "movies", "web", ["4K", "Dual audio"], "4K dual audio, one player.", False),
    ("Bikiniflix", "https://bikiniflix.xyz/", "movies", "web", ["4K", "Dual audio", "Subs"], "4K dual audio with external subs.", False),
    ("NEPU", "https://nepu.io/", "movies", "web", ["4K", "Subs"], "Dedicated 4K server with status page.", False),
    ("EE3", "https://ee3.me/", "movies", "web", ["1080p", "Sign-up"], "Invite-style site; codes mpgh / 1hack.", False),
    ("PressPlay", "https://pressplayz.top/", "movies", "web", ["1080p", "Subs"], "Simple 1080p player.", False),
    ("ShowBox", "https://www.showbox.media/", "movies", "web", ["4K", "Dual audio", "Subs"], "Needs a throwaway account, but solid 4K.", False),
    ("AZMovies", "https://azmovies.to/", "movies", "web", ["1080p", "Subs"], "Long-running movie archive.", False),
    ("RidoMovies", "https://ridomovie.to/", "movies", "web", ["1080p", "Subs"], "1080p movies with external subs.", False),
    ("OnionPlay", "https://onionplay.ae/", "movies", "web", ["1080p"], "Choose the dedicated player first.", False),
    ("M4uHD", "https://m4uhd.vip/", "movies", "web", ["1080p"], "Old-school 1080p site with clones listed on rentry.", False),
    ("FshareTV", "https://fsharetv.co/", "movies", "web", ["1080p"], "Plain 1080p catalogue.", False),
    ("PrimeWire", "https://www.primewire.mov/", "movies", "web", ["1080p", "Third-party hosts"], "Huge catalogue, mixed hosts; status at primewire.nexus.", False),
    ("LookMovie", "https://lookmovie2.to/", "movies", "web", ["480p", "Subs"], "Big library, 480p, no account needed.", False),
    ("MovieBox", "https://moviebox.co/", "movies", "web", ["1080p"], "1080p with several mirrors.", False),
    ("YesMovies", "https://ww1.yesmovies.ag/", "movies", "web", ["720p"], "720p backup site.", False),
    ("HollyMovieHD", "https://hollymoviehd.cc/", "movies", "web", ["1080p"], "1080p with extra mirrors.", False),
    ("AZ Series", "https://azseries.org/", "movies", "web", ["1080p", "Third-party hosts"], "TV-first companion to AZMovies.", False),
    ("Best Series", "https://topsrs.day/", "movies", "web", ["1080p", "Third-party hosts"], "TV series with multiple hosts; bstsrs.in is dead.", False),
    ("NOXX", "https://noxx.gg/", "movies", "web", ["1080p", "Third-party hosts"], "TV-focused player.", False),

    # Multi-server
    ("ZetMoon", "https://zetmoon.live/", "movies", "web", ["4K", "Many sources", "Popup-free"], "39 selectable sources, popup-free.", True),
    ("VylaTube", "https://yt.vyla.cc/", "movies", "web", ["4K", "Many sources"], "66 sources — the biggest switchboard here.", False),
    ("HydraHD", "https://hydrahd.gd/", "movies", "web", ["4K", "Many sources"], "13+ sources with a status page.", False),
    ("HDToday", "https://hdtoday.com.tr/", "movies", "web", ["1080p", "Many sources"], "38 sources, familiar HDToday UI.", False),
    ("Cineshine", "https://cineshine.org/", "movies", "web", ["1080p", "Many sources"], "38 sources, popup-free.", False),
    ("MilkBox", "https://milkbox.fyi/", "movies", "web", ["1080p", "Many sources"], "40 sources in a tidy grid.", False),
    ("Ev01", "https://ev01.ws/", "movies", "web", ["1080p", "Many sources"], "54 sources for hard-to-find titles.", False),
    ("WatchOrbit", "https://watchorbit.me/", "movies", "web", ["1080p", "Many sources"], "51 sources with a modern player.", False),
    ("DuaFile", "https://duafile.com/", "movies", "web", ["1080p", "Many sources", "Downloads"], "57 sources plus download links.", False),
    ("Primeshows", "https://www.primeshows.org/", "movies", "web", ["1080p", "Many sources"], "9 sources, ad toggle, TV-first.", False),
    ("Pawflix", "https://pawflix.foo.ng/", "movies", "web", ["1080p", "Many sources", "Discord invite"], "41 sources; Discord invite for access.", False),
    ("CinebyTV", "https://cinebytv.com/", "movies", "web", ["1080p", "Many sources"], "16-source player with a clean UI.", False),

    # ----------------------------------------------------------------- anime
    ("Miruro", "https://miruro.to/", "anime", "web", ["Subs", "Dub", "4K", "Auto-next"], "Best all-round anime site; status at status.miruro.com.", True),
    ("Ani.pm", "https://anipm.pk/", "anime", "web", ["Subs", "Dub", "4K"], "Fast player, many mirror domains.", True),
    ("Re:ANIME", "https://reanime.cz/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Polished player; index at reindex.to.", True),
    ("KickAssAnime", "https://kaa.lt/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Reliable sub/dub with auto-next.", False),
    ("Gotaku", "https://gotaku.to/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Plenty of mirrors at igotaku.to.", False),
    ("MKissa", "https://mkissa.to/", "anime", "web", ["Subs", "Dub"], "Sub and dub, neat catalogue.", False),
    ("AnimeX", "https://animex.one/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Modern UI, auto-next.", False),
    ("AniLight", "https://anilight.live/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Lightweight anime player.", False),
    ("NekoWatch", "https://nekowatch.xyz/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Sub/dub with a queue.", False),
    ("Anistream", "https://anistream.one/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Simple 1080p anime site.", False),
    ("WeebTube", "https://weebtube.cc/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Anime-first layout, auto-next.", False),
    ("JustAnime", "https://justanime.to/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Clean catalogue; mirrors at projectjust.xyz.", False),
    ("Anime Nexus", "https://anime.nexus/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Fast player from the AniList community.", False),
    ("Kuroko", "https://kuroko.cc/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Good catalogue for seasonal shows.", False),
    ("AnimePahe", "https://animepahe.pw/", "anime", "web", ["Hard subs", "Dub", "Downloads"], "Classic site with downloads; Cloudflare-gated.", False),
    ("AniZone", "https://anizone.to/", "anime", "web", ["Subs"], "Subs only, quick player.", False),
    ("Lunar", "https://lunarx.to/", "anime", "web", ["Subs", "Dub"], "Sub/dub with Telegram updates.", False),
    ("AniChan", "https://anichan.to/", "anime", "web", ["Subs", "Dub"], "Smaller but consistent library.", False),
    ("YumeZone", "https://yumezone.live/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Hard and soft subs with dub.", False),
    ("AnimeTVplus", "https://animetvplus.xyz/", "anime", "web", ["Subs", "Dub"], "Sub/dub with mirror AniHost.", False),
    ("2Dhive", "https://2dhive.com/", "anime", "web", ["Subs", "Dub"], "Clean 2D-themed player.", False),
    ("Tsukuyomi", "https://tsukuyomi.tv/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Auto-next with Discord community.", False),
    ("Shonen", "https://shonen.to/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Shonen-focused catalogue.", False),
    ("Tatakai", "https://tatakai.me/", "anime", "web", ["Subs", "Dub"], "Extension-based catalogue on the web.", False),
    ("AnimeOnsen", "https://animeonsen.xyz/", "anime", "web", ["Subs", "720p"], "Old-school 720p player.", False),
    ("Yomi", "https://yomi.to/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Sub/dub with mirror sakusaku.to.", False),
    ("Zenbu", "https://zen-bu.cc/", "anime", "web", ["Subs", "Dub", "Auto-next"], "Auto-next sub/dub site.", False),
    ("9anime", "https://9animstv.to/", "anime", "web", ["Subs", "Dub"], "One of many current 9anime mirrors.", False),
    ("EverythingMoe", "https://everythingmoe.com/", "anime", "web", ["Index", "Apps", "Drama"], "The best anime site and app index; also covers drama.", True),
    ("Wotaku", "https://wotaku.wiki/websites", "anime", "web", ["Index", "Downloads", "Software"], "Anime index with a download tab and extension guides.", False),
    ("The Index", "https://theindex.moe/library/anime", "anime", "web", ["Index", "Reviews", "DDL"], "Detailed pros/cons for every anime site.", False),
    ("JustIndex", "https://justindex.cc/", "anime", "web", ["Index", "App list"], "Cleanest modern anime index; mirrors at projectjust.xyz.", True),
    ("W2W", "https://w2w.lol/", "anime", "web", ["Index", "Movies", "Live TV"], "Where 2 Watch: 112 hand-sorted free sites with regular link checks.", True),
    ("Kuroiru", "https://kuroiru.co/", "anime", "web", ["Search"], "Multi-site anime search engine.", False),
    ("AnimeXin", "https://animexin.dev/", "anime", "web", ["Donghua", "Subs"], "Donghua with English subs.", False),
    ("Lucifer Donghua", "https://luciferdonghua.in/", "anime", "web", ["Donghua", "Subs"], "Big donghua library.", False),
    ("DonghuaStream", "https://donghuastream.org/", "anime", "web", ["Donghua", "Subs"], "Chinese animation streaming.", False),

    # ------------------------------------------------------------- downloads
    ("AniDL", "https://anidl.org/", "downloads", "web", ["Batch DL", "No ads", "1080p"], "No-ad anime downloads with batches.", True),
    ("AnimeTosho", "https://animetosho.org/", "downloads", "web", ["DDL", "Torrent", "Subs"], "Mirrors public trackers and attaches subs/mediainfo.", True),
    ("Beatrice Raws", "https://beatrice-raws.org/", "downloads", "web", ["Raws", "Batch DL"], "High-quality raw releases.", False),
    ("Kayoanime", "https://kayoanime.com/", "downloads", "web", ["Batch DL", "1080p"], "Batch packs in 1080p.", False),
    ("NoobSubs", "https://noobftp1.noobsubs.com/", "downloads", "web", ["Batch DL"], "Long-running direct-download FTP mirror.", False),
    ("Otakuness", "https://otakuness.top/", "downloads", "web", ["DDL", "1080p"], "Nyaa-backed DDL service.", False),
    ("Tokyo Toshokan", "https://www.tokyotosho.info/", "downloads", "web", ["Torrent", "DDL"], "Old-school tracker and DDL search.", False),
    ("AnimeOut", "https://animeout.xyz/", "downloads", "web", ["Batch DL", "1080p"], "Batch downloads; Cloudflare-gated.", False),
    ("nibl", "https://nibl.co.uk/", "downloads", "web", ["IRC", "XDCC"], "IRC XDCC bot index.", False),

    # ---------------------------------------------------------------- drama
    ("KissKH", "https://kisskh.co/", "drama", "web", ["Subs", "Dub", "Asian"], "Huge K/C/J drama library; mirrors rotate.", True),
    ("DramaHQ", "https://dramahq.tv/", "drama", "web", ["Subs"], "Fast Asian drama player.", False),
    ("KissBae", "https://kissbae.com/", "drama", "web", ["Subs"], "KissKH alternative.", False),
    ("DramaNice", "https://dramanice.boo/", "drama", "web", ["Subs"], "Ongoing dramas with subs.", False),
    ("MyAsianTV", "https://myasiantv.com.bz/", "drama", "web", ["Subs"], "Large Asian drama catalogue.", False),
    ("AsiaFlix", "https://asiaflix.net/", "drama", "web", ["Subs"], "Movies and drama from across Asia.", False),
    ("GoPlay", "https://goplay.su/", "drama", "web", ["Subs", "VPN"], "Wide catalogue; new domains are posted on Discord.", False),
    ("Vidbox", "https://vidbox.wtf/asian-drama", "drama", "web", ["Subs"], "Drama section of Vidbox.", False),
    ("AsianCrush", "https://www.asiancrush.com/", "drama", "web", ["Subs", "Free with ads"], "Legal-ish free tier with ads.", False),
    ("OnDemandChina", "https://www.ondemandchina.com/", "drama", "web", ["Subs"], "Chinese films and series.", False),
    ("Einthusan", "https://einthusan.tv/", "drama", "web", ["Indian", "VPN"], "Indian cinema; VPN may be needed.", False),
    ("DramaFren", "https://dramafren.org/", "drama", "web", ["Vertical drama", "Mini-series"], "Short vertical dramas.", False),

    # ----------------------------------------------------------------- live
    ("TVChannelLists", "https://www.tvchannellists.com/", "live", "web", ["Index", "EPG"], "Channel lists and schedules for IPTV setup.", True),
    ("NTV", "https://ntv.st/", "live", "web", ["Live TV", "Sports", "Aggregator"], "Big live TV and sports aggregator; mirror ntvx.link.", True),
    ("DaddyLive", "https://thedaddy.li/", "live", "web", ["Live TV", "Sports"], "Huge channel list, sports included.", True),
    ("Famelack", "https://famelack.com/", "live", "web", ["Live TV", "Sports", "Globe"], "Globe-style channel browser.", False),
    ("EasyWebTV", "https://zhangboheng.github.io/Easy-Web-TV-M3u8/", "live", "web", ["IPTV", "M3U8"], "Open-source web IPTV player.", False),
    ("IPTV Web", "https://iptv-web.app/", "live", "web", ["IPTV", "Live TV"], "Browser IPTV player.", False),
    ("Cinevid", "https://cinevid.sbs/channels", "live", "web", ["Live TV", "Sports"], "Channel grid with status page.", False),
    ("kool.to", "https://kool.ws/", "live", "web", ["European", "Live TV"], "European channels, several mirrors.", False),
    ("huhu.to", "https://huhu.to/", "live", "web", ["European", "Live TV"], "European live TV.", False),
    ("vavoo", "https://vavoo.to/", "live", "web", ["European", "Live TV"], "European channel list.", False),
    ("TVNow", "https://tvnow.st/", "live", "web", ["Live TV", "Sports"], "General live TV.", False),
    ("Matchora", "https://matchora.st/channels", "live", "web", ["Sports", "Live TV"], "Sports-first channel grid.", False),
    ("Xumo Play", "https://play.xumo.com/networks", "live", "web", ["US", "Free with ads"], "Free US live channels.", False),
    ("FreeTVGarden", "https://freetvgarden.com/", "live", "web", ["Live TV", "Globe"], "Worldwide channel browser.", False),
    ("PFlix Live", "https://pflix.net/live", "live", "web", ["Live TV", "Sports"], "Live section of PFlix.", False),
    ("Global Free TV", "https://www.globalfreetv.com/", "live", "web", ["Live TV"], "Global channel list.", False),
    ("VipoTV", "https://vipotv.com/", "live", "web", ["Sports", "Live TV"], "Sports-heavy IPTV site.", False),
    ("TimStreams", "https://tim-streams.com/", "live", "web", ["Sports", "Live events"], "Event-first sports streams.", True),
    ("StreamCorner", "https://strmcrnr.st/", "live", "web", ["Sports", "Live events"], "Reliable sports mirrors (streamcorner.foo).", False),
    ("StreamFree", "https://strmfree.pk/", "live", "web", ["Sports", "Live events"], "Sports streams with backups.", False),
    ("Sportsurge", "https://sportsurge.net/", "live", "web", ["Sports"], "Long-standing sports link hub.", False),
    ("Puffer", "https://puffer.stanford.edu/", "live", "web", ["US", "Sign-up"], "Stanford research live TV, US only.", False),

    # ---------------------------------------------------------------- legal
    ("Tubi", "https://tubitv.com/", "legal", "web", ["Free with ads", "Movies", "TV"], "Big legal free library, no account needed.", True),
    ("Pluto TV", "https://pluto.tv/", "legal", "web", ["Free with ads", "Live TV"], "Free movies, TV and live channels.", True),
    ("Plex", "https://watch.plex.tv/", "legal", "web", ["Free with ads", "Movies", "TV"], "Free streaming side of Plex.", True),
    ("Roku Channel", "https://therokuchannel.roku.com/", "legal", "web", ["US", "Free with ads"], "Free US movies and TV.", False),
    ("JustWatch", "https://www.justwatch.com/us?monetization_types=free", "legal", "web", ["Directory", "Free with ads"], "Find what is legally free on your services.", False),
    ("Internet Archive", "https://archive.org/details/moviesandfilms", "legal", "web", ["Classics", "Public domain"], "Classic and public-domain film archive.", True),
    ("Open Culture", "https://www.openculture.com/freemoviesonline", "legal", "web", ["Classics", "Free"], "Curated free film list.", False),
    ("Kanopy", "https://kanopy.com/", "legal", "web", ["Library card", "Movies"], "Free with a library card.", False),
    ("Hoopla", "https://www.hoopladigital.com/", "legal", "web", ["Library card", "Movies", "TV"], "Library-card streaming.", False),
    ("BBC iPlayer", "https://www.bbc.co.uk/iplayer", "legal", "web", ["UK", "Free"], "UK licence fee service; VPN for abroad.", False),
    ("7plus", "https://7plus.com.au/", "legal", "web", ["AU", "Free with ads"], "Australian free streaming.", False),
    ("Viki", "https://www.viki.com/", "legal", "web", ["Subs", "Asian drama"], "Legal Asian drama with excellent subs.", False),
    ("ARTE", "https://www.arte.tv/en", "legal", "web", ["Free", "Documentary"], "European public broadcaster, free films.", False),
    ("Filmzie", "https://filmzie.com/", "legal", "web", ["Free with ads", "Indie"], "Indie films, free with ads.", False),
    ("Official YouTube", "https://github.com/SuperAB123/Free-Official-Youtube-Content", "legal", "web", ["YouTube", "Official", "Index"], "Official free channels for cartoons, TV and sport.", True),

    # ----------------------------------------------------------------- apps
    ("Nuvio", "https://github.com/NuvioMedia/NuvioMobile", "apps", "android", ["Movies", "TV", "Anime", "Open source"], "Stremio-style all-rounder with a plugin library.", True),
    ("Stremio", "https://www.stremio.com/", "apps", "android", ["Movies", "TV", "Torrent"], "Classic addon-based media centre.", False),
    ("CloudStream", "https://github.com/recloudstream/cloudstream", "apps", "android", ["Movies", "TV", "Anime", "Extensions"], "Extension repos for nearly everything.", True),
    ("VyseTV", "https://vysetv.cc/", "apps", "android", ["Movies", "TV", "Live TV", "Open source"], "Movies, TV, anime and live channels in one app.", False),
    ("CineHD", "https://cinehd.dev/", "apps", "android", ["Movies", "TV", "Drama", "Live TV"], "Broad catalogue including drama and live TV.", False),
    ("SkyStream", "https://skystream.site/", "apps", "android", ["Movies", "TV", "Anime"], "Modern all-in-one streaming app.", False),
    ("KinoHD", "https://kinohd.app/", "apps", "android", ["Movies", "TV", "Anime"], "Fast player with subtitles.", False),
    ("Vyla Go", "https://vyla.cc/products/go", "apps", "android", ["Movies", "TV", "Anime"], "Vyla's mobile app.", False),
    ("P-Stream", "https://github.com/pennythiefuk/P-Stream-Releases", "apps", "android", ["Movies", "TV", "Anime"], "Native P-Stream build.", False),
    ("Flixclusive", "https://github.com/flixclusiveorg/Flixclusive", "apps", "android", ["Movies", "TV", "Plugins"], "Plugin-driven movies and TV.", False),
    ("Vega", "https://github.com/Zenda-Cross/vega-app", "apps", "android", ["Movies", "TV", "Open source"], "Lean open-source streamer.", False),
    ("Anikku", "https://anikku-app.github.io/", "apps", "android", ["Anime", "Extensions"], "Aniyomi fork with a big extension ecosystem.", True),
    ("AnymeX", "https://anymex.vercel.app/", "apps", "android", ["Anime", "Manga", "Extensions"], "Anime and manga in one tracker.", False),
    ("Hayase", "https://hayase.watch/", "apps", "android", ["Anime", "Torrent"], "Torrent streaming with extensions.", False),
    ("Tatakai App", "https://tatakai.app/", "apps", "android", ["Anime", "Extensions"], "Extension-based anime app.", False),
    ("AniStation", "https://www.anistation.top/", "apps", "android", ["Anime"], "Anime streaming app.", False),
    ("Animiru", "https://github.com/Quickdesh/Animiru", "apps", "android", ["Anime", "Open source"], "Open-source Aniyomi client.", False),
    ("FreeTV", "https://github.com/phstudio2/FreeTV", "apps", "android", ["Live TV", "Open source"], "Open-source live TV app.", False),
    ("Tiwee", "https://github.com/neffex97/Tiwee", "apps", "android", ["IPTV", "Open source"], "Clean IPTV player for any M3U list.", False),
    ("aDrama", "https://adrama.app/", "apps", "android", ["Drama", "Asian"], "Asian drama app.", False),
    ("Kodi", "https://kodi.tv/", "apps", "android", ["Movies", "TV", "Anime", "Addons"], "Media centre, build with your own addons.", False),
    ("Grayjay", "https://grayjay.app/", "apps", "android", ["YouTube", "Twitch", "Open source"], "Follow creators across platforms.", False),

    # iOS
    ("Nuvio iOS", "https://github.com/NuvioMedia/NuvioMobile", "apps", "ios", ["Movies", "TV", "Anime"], "Same catalogue as the Android app, via TestFlight.", False),
    ("Shirox", "https://shiroxapp.github.io/", "apps", "ios", ["Movies", "TV", "Anime", "Modules"], "Module-based iOS streamer.", True),
    ("Shiopa", "https://help.shiopa.com/docs/", "apps", "ios", ["Movies", "TV", "Anime"], "Polished iOS streaming app.", False),
    ("Vyla iGo", "https://vyla.cc/products/go", "apps", "ios", ["Movies", "TV", "Anime"], "iOS build of Vyla.", False),
    ("Ketsu", "https://ketsu.app/", "apps", "ios", ["Anime"], "Anime app for iPhone.", False),
    ("Manatan", "https://manatan.com/", "apps", "ios", ["Anime", "Manga"], "Anime and manga reader.", False),
    ("Tatakai iOS", "https://tatakai.app/", "apps", "ios", ["Anime", "Extensions"], "Tatakai for iOS.", False),
    ("Streamyfin", "https://github.com/streamyfin/streamyfin", "apps", "ios", ["Jellyfin", "Open source"], "Jellyfin client.", False),
    ("OutPlayer", "https://outplayer.app/", "apps", "ios", ["Player", "Subtitles"], "Swipe-friendly video player.", False),
    ("Infuse", "https://firecore.com/infuse", "apps", "ios", ["Player", "Subtitles"], "Premium player for network shares.", False),
]

# FMHY's stream-site grading (github.com/fmhy/FMHY/wiki/Stream-Site-Grading):
# ✔️ = redirect ads non-existent or easily disabled, 🟡 = some, ❌ = aggressive.
# This is our starting point; tags and the curated map below can override it.
ADS_GRADED = {
    "4Movie": "none", "7Movies": "none", "AZMovies": "some", "ArrowTV": "none",
    "Atlantic": "none", "Bikiniflix": "some", "BingeBang": "none", "Bingr": "none",
    "Chillflix": "none", "CineBros": "none", "CineLite": "none", "CinebyTV": "heavy",
    "Cinema BZ": "none", "CinemaOS": "none", "Cineshine": "none", "Daoban": "none",
    "DuaFile": "some", "EE3": "none", "Ev01": "heavy", "Flixer": "none",
    "FlyStream": "none", "FshareTV": "heavy", "Ghostflix": "none", "HDToday": "none",
    "HiveX": "none", "HollyMovieHD": "heavy", "HydraHD": "heavy", "Kaizoku": "none",
    "Koddo": "none", "LE MOVIE": "none", "M-Zone": "none", "M4uHD": "none",
    "Mapple": "heavy", "MeowTV": "none", "MilkBox": "heavy", "MoanaTV": "none",
    "Moonflix": "none", "MovieNerds": "none", "Movy": "none", "NEPU": "heavy",
    "NOVA": "none", "NOXX": "some", "Nexa": "none", "OnionPlay": "some",
    "Pawflix": "some", "PopcornMovies": "none", "PressPlay": "some", "PrimeWire": "heavy",
    "Primeshows": "none", "RIVO": "none", "Reeflix": "none", "Reelby": "none",
    "Reelix": "none", "RidoMovies": "heavy", "ShowBox": "none", "ShuttleTV": "none",
    "Sleepy": "none", "Spacedom": "none", "Stellar": "none", "SubZero": "none",
    "SweetFox": "none", "TaroFlix": "none", "ThugTV": "none", "Tonitrus": "none",
    "VidPlay": "none", "Vivarium": "none", "Vumeto": "none", "VylaTube": "none",
    "WatchOrbit": "heavy", "Way2Movies": "none", "Willow": "some", "YesMovies": "heavy",
    "Youplex": "heavy", "ZXCSTREAM": "none", "ZetMoon": "none",
}

# Hand-checked for the sections FMHY does not grade.
ADS_BY_NAME = {
    # Free & legal: official services, some ad-supported.
    "Tubi": "light", "Pluto TV": "light", "Plex": "light", "Roku Channel": "light",
    "JustWatch": "none", "Internet Archive": "none", "Open Culture": "none",
    "Kanopy": "none", "Hoopla": "none", "BBC iPlayer": "none", "7plus": "light",
    "Viki": "light", "ARTE": "none", "Filmzie": "light", "Official YouTube": "none",
    # Apps: open-source players are ad-free; a few web-wrapper apps are not.
    "CineHD": "light", "SkyStream": "light", "KinoHD": "light", "Vyla Go": "light",
    "Vyla iGo": "light",
    # Live TV.
    "Xumo Play": "light", "Puffer": "none", "TVChannelLists": "none", "EasyWebTV": "none",
    # Downloads.
    "AniDL": "none", "AnimeTosho": "none", "Beatrice Raws": "none", "nibl": "none",
    "NoobSubs": "none", "Tokyo Toshokan": "light", "Otakuness": "light",
    "AnimeOut": "light", "Kayoanime": "heavy",
    # Drama.
    "AsianCrush": "light", "KissKH": "heavy",
    # Indexes and directories.
    "EverythingMoe": "none", "Wotaku": "none", "The Index": "none", "JustIndex": "none",
    "W2W": "none", "Kuroiru": "none",
}


def ads_level(name: str, tags: list[str], cat: str) -> str:
    if name in ADS_BY_NAME:
        return ADS_BY_NAME[name]
    lowered = {t.lower() for t in tags}
    if "no ads" in lowered or "popup-free" in lowered:
        return "none"
    if "ad toggle" in lowered or "free with ads" in lowered:
        return "light"
    if name in ADS_GRADED:
        level = ADS_GRADED[name]
        return "light" if level == "some" else level
    if cat in ("legal", "apps"):
        return "none"
    if cat == "downloads":
        return "light"
    # Unrated free streaming, live and drama sites almost always run ads.
    return "heavy"


def slug(text: str) -> str:
    s = re.sub(r"[^a-z0-9]+", "-", text.lower()).strip("-")
    return s or "entry"


def main() -> None:
    seen: dict[str, int] = {}
    rows = []
    for name, url, cat, platform, tags, note, pick in E:
        base = slug(name)
        n = seen.get(base, 0)
        seen[base] = n + 1
        eid = base if n == 0 else f"{base}-{n + 1}"
        rows.append({
            "id": eid,
            "name": name,
            "url": url,
            "cat": cat,
            "platform": platform,
            "tags": tags,
            "note": note,
            "pick": pick,
            "ads": ads_level(name, tags, cat),
        })
    out = Path(__file__).resolve().parent.parent / "app/src/main/assets/catalog.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    document = {"version": SCHEMA_VERSION, "entries": rows}
    out.write_text(json.dumps(document, ensure_ascii=False, indent=1) + "\n")
    picks = sum(1 for r in rows if r["pick"])
    cats = {}
    for r in rows:
        cats[r["cat"]] = cats.get(r["cat"], 0) + 1
    print(f"wrote {len(rows)} entries ({picks} picks) -> {out}")
    print(", ".join(f"{k}:{v}" for k, v in cats.items()))


if __name__ == "__main__":
    main()
