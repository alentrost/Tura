package com.example.tura.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class CatalogDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "tura.db";
    public static final int DATABASE_VERSION = 2;

    public static final String TABLE_ITEMS = "catalog_items";
    public static final String COL_ID = "_id";
    public static final String COL_TITLE = "title";
    public static final String COL_SUBTITLE = "subtitle";
    public static final String COL_CATEGORY = "category";
    public static final String COL_SHORT_DESC = "short_description";
    public static final String COL_LONG_DESC = "long_description";
    public static final String COL_LOCATION = "location";
    public static final String COL_EXPERIENCE_TYPE = "experience_type";
    public static final String COL_RATING = "rating";
    public static final String COL_IMAGE_NAME = "image_name";
    public static final String COL_FAVORITE = "favorite";
    public static final String COL_FEATURED = "featured";

    public CatalogDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_ITEMS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_SUBTITLE + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_SHORT_DESC + " TEXT NOT NULL, "
                + COL_LONG_DESC + " TEXT NOT NULL, "
                + COL_LOCATION + " TEXT NOT NULL, "
                + COL_EXPERIENCE_TYPE + " TEXT NOT NULL, "
                + COL_RATING + " REAL NOT NULL DEFAULT 4.5, "
                + COL_IMAGE_NAME + " TEXT NOT NULL, "
                + COL_FAVORITE + " INTEGER NOT NULL DEFAULT 0, "
                + COL_FEATURED + " INTEGER NOT NULL DEFAULT 0"
                + ")";
        db.execSQL(createTable);
        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Upgrade existing seeded artwork names non-destructively so user edits/additions persist
            updateImageByTitle(db, "Postojnska jama", "img_postojna");
            updateImageByTitle(db, "Logarska dolina", "img_logarska");
            updateImageByTitle(db, "Ptuj", "img_ptuj");
            updateImageByTitle(db, "Maribor", "img_maribor");
            updateImageByTitle(db, "Škofja Loka", "img_skofja_loka");
            updateImageByTitle(db, "Blejska kremšnita", "img_kremsnita");
            updateImageByTitle(db, "Kranjska klobasa", "img_klobasa");
            updateImageByTitle(db, "Kraški pršut in teran", "img_prsut");
            updateImageByTitle(db, "Prekmurska gibanica", "img_gibanica");
            updateImageByTitle(db, "Idrijski žlikrofi", "img_zlikrofi");
        }
    }

    private void updateImageByTitle(SQLiteDatabase db, String title, String newImage) {
        ContentValues cv = new ContentValues();
        cv.put(COL_IMAGE_NAME, newImage);
        db.update(TABLE_ITEMS, cv, COL_TITLE + "=?", new String[]{title});
    }

    private void seedInitialData(SQLiteDatabase db) {
        // --- KATEGORIJA 1: NARAVA IN GORE (5 elementov) ---
        insertSeed(db,
                "Blejsko jezero",
                "Alpski biser z otočkom in gradom na pečini",
                CatalogItem.CAT_NATURE,
                "Slikovito ledeniško jezero z edinstvenim otokom, cerkvico in 6 km dolgo sprehajalno potjo.",
                "Blejsko jezero je ena najbolj prepoznavnih naravnih znamenitosti Slovenije. Obdajajo ga slikoviti vrhovi Julijskih Alp in Karavank, sredi kristalno čiste vode pa leži edini naravni otok v državi.\n\nObiskovalci se lahko na otok zapeljejo s tradicionalnim lesenim čolnom pletno, se povzpnejo po 99 kamnitih stopnicah in pozvonijo na zvon želja v cerkvi Marijinega vnebovzetja.\n\nOkoli jezera vodi urejena 6 kilometrov dolga sprehajalna pot, ki ponuja čudovite razglede na Blejski grad na mogočni skali, v poletnih mesecih pa tudi osvežitev v urejenih kopališčih.",
                "Bled, Gorenjska",
                "Družinsko",
                4.9f,
                "img_bled",
                true,
                true);

        insertSeed(db,
                "Triglavski narodni park",
                "Edini narodni park v Sloveniji v srcu Julijskih Alp",
                CatalogItem.CAT_NATURE,
                "Mogočni vrhovi, ledeniške doline, gorska jezera in neokrnjena alpska flora ter favna.",
                "Triglavski narodni park obsega večji del vzhodnih Julijskih Alp in nosi ime po najvišjem slovenskem vrhu Triglavu (2864 m). Park varuje izjemno naravno in kulturno dediščino visokogorja.\n\nMed najbolj obiskanimi točkami so Dolina Triglavskih jezer, slap Savica, korita Mostnice, Pokljuka ter visokogorski prelazi z osupljivimi panoramami. Mreža označenih planinskih poti omogoča tako lahkotne družinske izlete kot zahtevne visokogorske vzpone.\n\nPri obisku parka veljajo jasna pravila varovanja narave: hoja po označenih poteh, mirno opazovanje divjadi in skrb za čisto okolje.",
                "Julijske Alpe, Bohinj / Kranjska Gora",
                "Aktivno",
                5.0f,
                "img_triglav",
                true,
                true);

        insertSeed(db,
                "Postojnska jama",
                "Kraljica podzemnega kraškega sveta",
                CatalogItem.CAT_NATURE,
                "Več kot 24 kilometrov dolg jamski sistem z znamenitim podzemnim vlakcem in človeško ribico.",
                "Postojnska jama je največja turistična jama v Evropi in zibelka krasoslovja. Reka Pivka je skozi milijone let izklesala mogočne dvorane, rove in galerije, okrašene z osupljivimi kapniki.\n\nOgled se začne z edinstveno vožnjo s podzemnim vlakcem skozi osvetljene dvorane, nadaljuje pa s pešpotjo mimo znamenitega petmetrskega belega stalagmita Briljant, ki je simbol jame.\n\nV jami živi več kot 150 vrst jamskih živali, med katerimi je najbolj znana človeška ribica (Proteus anguinus), ki jo lahko obiskovalci spoznajo v bližnjem Vivariju.",
                "Postojna, Notranjska",
                "Družinsko",
                4.8f,
                "img_postojna",
                false,
                true);

        insertSeed(db,
                "Dolina Soče",
                "Smaragdna reka in raj za aktivnosti na prostem",
                CatalogItem.CAT_NATURE,
                "Kristalno turkizna reka Soča s koriti, visečimi mostovi, slapovi in vodnimi športi.",
                "Reka Soča slovi po svoji izjemni smaragdni barvi, ki jo ohranja vse od izvira v Trenti do izliva. Njena dolina ponuja popolno ravnovesje med mirno naravo in adrenalinskimi doživetji.\n\nObiskovalci lahko raziščejo Velika korita Soče, slap Kozjak pri Kobaridu, Tolminska korita in zgodovinsko Pot miru iz prve svetovne vojne.\n\nDolina je priljubljena destinacija za rafting, kajakaštvo, soteskanje, jadralno padalstvo ter kolesarjenje po razglednih gorskih poteh.",
                "Bovec / Kobarid / Tolmin",
                "Aktivno",
                4.9f,
                "img_soca",
                false,
                true);

        insertSeed(db,
                "Logarska dolina",
                "Ena najlepših ledeniških dolin v Evropi",
                CatalogItem.CAT_NATURE,
                "Krajinski park pod Kamniško-Savinjskimi Alpami s 90-metrskim slapom Rinka.",
                "Logarska dolina se razteza sedem kilometrov globoko v osrčje Kamniško-Savinjskih Alp. Zaradi trajnostnega upravljanja in ohranjene alpske krajine velja za vzor odgovornega turizma.\n\nSkozi dolino vodi poučna naravoslovno-etnografska pot, ki obiskovalca popelje mimo tradicionalnih kmetij, oglarske bajte in izvira reke Savinje do mogočnega slapa Rinka.\n\nPozimi dolina privablja tekače na smučeh in ljubitelje mirnih zimskih sprehodov, poleti pa planince na poti proti Okrešlju in visokim vrhovom.",
                "Solčava, Savinjska",
                "Aktivno",
                4.7f,
                "img_logarska",
                false,
                false);

        // --- KATEGORIJA 2: MESTA IN KULTURA (5 elementov) ---
        insertSeed(db,
                "Ljubljana",
                "Zelena prestolnica z arhitekturo Jožeta Plečnika",
                CatalogItem.CAT_CITIES,
                "Živahno staro mestno jedro ob Ljubljanici, Tromostovje, Zmajski most in Ljubljanski grad.",
                "Ljubljana združuje šarm srednjeevropskega mesta z mediteransko sproščenostjo. Središče mesta je zaprto za motorni promet, kar ustvarja prijetno vzdušje za sprehode ob reki Ljubljanici.\n\nMestno podobo je neizbrisno zaznamoval arhitekt Jože Plečnik, čigar dela – med njimi Tromostovje, tržnica, Narodna in univerzitetna knjižnica ter Križanke – so uvrščena na UNESCO-v seznam svetovne dediščine.\n\nNad mestom se dviga Ljubljanski grad, do katerega peljeta pešpot in tirna vzpenjača, z grajskega stolpa pa se odpre razgled vse do Alp.",
                "Ljubljana, Osrednja Slovenija",
                "Kulturno",
                4.8f,
                "img_ljubljana",
                true,
                true);

        insertSeed(db,
                "Piran",
                "Beneški biser slovenske obale",
                CatalogItem.CAT_CITIES,
                "Ozke kamnite uličice, Tartinijev trg, mestno obzidje in razgled s cerkve sv. Jurija.",
                "Piran leži na slikovitem polotoku ob Jadranskem morju in velja za najbolje ohranjeno srednjeveško obalno mesto v Sloveniji. Njegova arhitektura jasno odraža stoletni vpliv Beneške republike.\n\nOsrednji Tartinijev trg je posvečen slavnemu violinistu in skladatelju Giuseppeju Tartiniju. Od tam se ozke ulice vzpenjajo do cerkve sv. Jurija z značilnim zvonikom ter do ohranjenega mestnega obzidja.\n\nOb sončnem zahodu na Punti se odpirajo čudoviti pogledi na Tržaški zaliv, v bližini pa ležijo znamenite Sečoveljske soline.",
                "Piran, Slovenska Istra",
                "Kulturno",
                4.9f,
                "img_piran",
                false,
                true);

        insertSeed(db,
                "Ptuj",
                "Najstarejše slovensko mesto bogate rimske dediščine",
                CatalogItem.CAT_CITIES,
                "Ptujski grad nad Dravo, najstarejša vinska klet, Orfejev spomenik in tradicija kurentovanja.",
                "Ptuj ima več kot dva tisoč let dokumentirane zgodovine, saj je bil že v rimskem času pomembno mesto Poetovio. Slikovito veduto ustvarjajo rdeče strehe, Mestni stolp in mogočni Ptujski grad nad reko Dravo.\n\nV gradu domuje Pokrajinski muzej z dragocenimi zbirkami zgodovinskih glasbil, orožja in tradicionalnih pustnih mask. Ptujska vinska klet hrani najstarejše slovensko arhivsko vino iz leta 1917.\n\nVsako zimo mesto zaživi v času Kurentovanja, katerega obhodi kurentov so vpisani na UNESCO-v seznam nesnovne kulturne dediščine.",
                "Ptuj, Štajerska",
                "Kulturno",
                4.6f,
                "img_ptuj",
                false,
                false);

        insertSeed(db,
                "Maribor",
                "Mesto najstarejše trte na svetu ob reki Dravi",
                CatalogItem.CAT_CITIES,
                "Lent z več kot 400 let staro trto, Glavni trg, Pohorje in bogata vinska kultura.",
                "Maribor, drugo največje slovensko mesto, leži ob reki Dravi v neposredni bližini zelenega Pohorja in vinorodnih gričev. Zgodovinski predel Lent je srce kulturnega in družabnega dogajanja.\n\nNa Lentu uspeva Žametovka oziroma Stara trta, ki je z več kot 400 leti uradno najstarejša žlahtna vinska trta na svetu. Mesto se ponaša tudi z eno največjih klasičnih vinskih kleti v Evropi pod Trgom svobode.\n\nPoleti mesto gosti mednarodni Festival Lent, v vseh letnih časih pa ponuja hiter pobeg z gondolo na Mariborsko Pohorje.",
                "Maribor, Podravje",
                "Kulturno",
                4.5f,
                "img_maribor",
                false,
                false);

        insertSeed(db,
                "Škofja Loka",
                "Srednjeveško mesto tisočletne obrti in pasijona",
                CatalogItem.CAT_CITIES,
                "Ohranjeno srednjeveško jedro, Loški grad, Kamniti most in Škofjeloški pasijon.",
                "Škofja Loka je eno najbolje ohranjenih srednjeveških mest v Sloveniji, umeščeno ob sotočju Poljanske in Selške Sore. Mestni trg in Spodnji trg krasijo barvite meščanske hiše s poslikanimi fasadami.\n\nNad mestom kraljuje Loški grad z bogatim muzejem in grajskim vrtom, čez reko pa vodi več kot 600 let star Kamniti oziroma Kapucinski most.\n\nMesto je znano po bogati rokodelski tradiciji ter po Škofjeloškem pasijonu – najstarejšem ohranjenem dramskem besedilu v slovenskem jeziku.",
                "Škofja Loka, Gorenjska",
                "Kulturno",
                4.7f,
                "img_skofja_loka",
                false,
                false);

        // --- KATEGORIJA 3: KULINARIKA (5 elementov) ---
        insertSeed(db,
                "Blejska kremšnita",
                "Ikonična sladica z zlato listnato skorjico",
                CatalogItem.CAT_CULINARY,
                "Hrustljavo listnato testo, bogata vaniljeva krema in rahla stepena smetana po izvirnem receptu.",
                "Originalna blejska kremna rezina je nastala leta 1953 pod rokami slaščičarskega mojstra Ištvana Lukačevića in od takrat postala nepogrešljiv kulinarični simbol Bleda.\n\nPripravljena je iz popolnega razmerja maslenega listnatega testa, tople jajčne vaniljeve kreme, bogate plasti stepene sladke smetane in hrustljave vrhnje skorjice, posute s sladkorjem v prahu.\n\nVsaka rezina meri natančno 7 krat 7 centimetrov, najbolje pa se prileže ob skodelici kave s pogledom na Blejsko jezero in otok.",
                "Bled, Gorenjska",
                "Družinsko",
                4.9f,
                "img_kremsnita",
                false,
                true);

        insertSeed(db,
                "Kranjska klobasa",
                "Zaščitena tradicionalna mesna specialiteta",
                CatalogItem.CAT_CULINARY,
                "Dimljena svinjska klobasa z zaščiteno geografsko označbo, postrežena s hrenom in gorčico.",
                "Kranjska klobasa ima skoraj dvestoletno tradicijo in je v Evropski uniji zaščitena z geografsko označbo. Izdelujejo jo izključno certificirani proizvajalci po strogem receptu.\n\nVsebuje grobo mleto svinjsko meso najboljše kakovosti, trdo slanino, morsko sol, česen in poper, rahlo pa je prekajena na bukovem lesu in zaprta z leseno špilo.\n\nTradicionalno jo postrežemo vročo s kajzerico, sveže naribanim hrenom, gorčico ali kot prilogo k dušenemu kislemu zelju in repi.",
                "Kranj, Gorenjska",
                "Družinsko",
                4.6f,
                "img_klobasa",
                false,
                false);

        insertSeed(db,
                "Kraški pršut in teran",
                "Okus burje in rdeče kraške zemlje",
                CatalogItem.CAT_CULINARY,
                "Na kraški burji sušeni pršut in rubinasto rdeče vino teran iz avtohtone sorte refošk.",
                "Kraški pršut nastaja v edinstvenem podnebju Krasa, kjer hladna burja in topli mediteranski vetrovi ustvarjajo idealne pogoje za počasno, naravno zorenje mesa brez dimljenja.\n\nPo najmanj dvanajstih mesecih sušenja razvije nežno aromo, rubinasto barvo in poln, uravnotežen okus. Najboljši je ročno narezan na tanke rezine ob domačem kruhu in kraškem siru.\n\nPopoln spremljevalec je Kraški teran – značilno polno rdeče vino z visoko vsebnostjo mlečne kisline, ki uspeva na železovi kraški jerini.",
                "Kras (Štanjel, Dutovlje)",
                "Kulturno",
                4.8f,
                "img_prsut",
                false,
                false);

        insertSeed(db,
                "Prekmurska gibanica",
                "Kraljica slovenskih prazničnih sladic",
                CatalogItem.CAT_CULINARY,
                "Bogata večplastna sladica z makom, skuto, orehi in jabolki v vlečenem testu.",
                "Prekmurska gibanica je zaščitena kot jed z zajamčeno tradicionalno posebnostjo in velja za eno najbolj dovršenih sladic srednjeevropske kulinarike.\n\nNjeno bogastvo tvorijo natančno zaporedne plasti krhkega in vlečenega testa ter štirih nadevov: makovega, skutnega, orehovega in jabolčnega, ki se ponovijo dvakrat in ustvarijo izjemno sočnost.\n\nNekoč je bila nepogrešljiva na porokah in velikih kmečkih praznikih v Prekmurju, danes pa navdušuje sladokusce po vsej Sloveniji.",
                "Murska Sobota, Prekmurje",
                "Družinsko",
                4.9f,
                "img_gibanica",
                false,
                false);

        insertSeed(db,
                "Idrijski žlikrofi",
                "Rudarska kulinarična dediščina značilne oblike",
                CatalogItem.CAT_CULINARY,
                "Testeni žepki s krompirjevim nadevom, zelišči in tradicionalno mesno omako bakalca.",
                "Idrijski žlikrofi so prva slovenska jed, ki je prejela evropsko zaščito zajamčene tradicionalne posebnosti. Njihova zgodovina je tesno povezana z idrijskimi rudarji in čipkaricami.\n\nPripravljeni so iz tanko razvaljanega rezančnega testa, napolnjenega s skrbno začinjenim nadevom iz krompirja, čebule, zaseke, majarona in drobnjaka ter oblikovani v značilen klobuček.\n\nNajbolj znana priloga k žlikrofom je bakalca – aromatična omaka iz koštrunovine ali govedine in zelenjave, odlični pa so tudi z ocvirki ali gobovo omako.",
                "Idrija, Severna Primorska",
                "Kulturno",
                4.7f,
                "img_zlikrofi",
                false,
                false);
    }

    private void insertSeed(SQLiteDatabase db, String title, String subtitle, String category,
                            String shortDesc, String longDesc, String location,
                            String experienceType, float rating, String imageName,
                            boolean favorite, boolean featured) {
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, title);
        cv.put(COL_SUBTITLE, subtitle);
        cv.put(COL_CATEGORY, category);
        cv.put(COL_SHORT_DESC, shortDesc);
        cv.put(COL_LONG_DESC, longDesc);
        cv.put(COL_LOCATION, location);
        cv.put(COL_EXPERIENCE_TYPE, experienceType);
        cv.put(COL_RATING, rating);
        cv.put(COL_IMAGE_NAME, imageName);
        cv.put(COL_FAVORITE, favorite ? 1 : 0);
        cv.put(COL_FEATURED, featured ? 1 : 0);
        db.insert(TABLE_ITEMS, null, cv);
    }
}
