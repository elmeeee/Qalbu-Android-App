import json

data = {
    "k10": {
        "de": "Dem gehört, was in den Himmeln und was auf der Erde ist. Und ob ihr offenbart, was in euren Seelen ist, oder es verbergt, Allah wird euch dafür zur Rechenschaft ziehen. Er verzeiht, wem Er will, und Er straft, wen Er will. Und Allah hat zu allem die Macht.",
        "tr": "Göklerde ve yerde ne varsa hepsi Allah'ındır. İçinizdekileri açığa vursanız da gizleseniz de Allah onunla sizi hesaba çeker. Sonra dilediğini bağışlar, dilediğine azap eder. Allah her şeye kadirdir.",
        "fr": "C'est à Allah qu'appartient tout ce qui est dans les cieux et sur la terre. Que vous manifestiez ce qui est en vous ou que vous le cachiez, Allah vous en demandera compte. Puis Il pardonne à qui Il veut et châtie qui Il veut. Et Allah est Capable de toute chose.",
        "ja": "天にあるものも地にあるものも、すべてアッラーの所有である。あなたがたが自分の心の中にあることを表わそうとも、隠そうとも、アッラーはそれについてあなたがたを問いただされる。そして御心に適う者を許し、御心に適う者を罰せられる。アッラーはすべてのことについて全能であられる。",
        "ko": "하늘들에 있는 것과 땅에 있는 모든 것이 하느님의 것이라. 너희가 너희 마음속에 있는 것을 드러내거나 숨기더라도 하느님께서는 그에 대해 너희를 심판하시리라. 그리하여 그분은 원하시는 자를 용서하시고 원하시는 자를 벌하시리라. 하느님께서는 모든 것에 능하시니라.",
        "pt": "Pertence a Allah tudo o que está nos céus e na terra. Quer manifesteis o que está em vós, quer o oculteis, Allah vos pedirá contas disso. Ele perdoa a quem quer e castiga a quem quer. E Allah é Onipotente sobre todas as coisas."
    },
    "k11": {
        "de": "Al-Baqarah (Vers 284)",
        "tr": "Bakara Suresi (284. Ayet)",
        "fr": "Al-Baqarah (Verset 284)",
        "ja": "アル・バカラ（第284節）",
        "ko": "알바카라 (284절)",
        "pt": "Al-Baqarah (Versículo 284)"
    },
    "k12": {
        "de": "Der Gesandte hat an das geglaubt, was zu ihm von seinem Herrn herabgesandt worden ist, und (auch) die Gläubigen: Jede(r) hat an Allah, Seine Engel, Seine Bücher und Seine Gesandten geglaubt. (Sie sagen:) „Wir machen keinen Unterschied zwischen keinem Seiner Gesandten.“ Und sie sagen: „Wir hören und gehorchen. Deine Vergebung, unser Herr! Und zu Dir ist der Ausgang.“",
        "tr": "Peygamber, Rabbinden kendisine indirilene inanmıştır, müminler de; hepsi Allah'a, meleklerine, kitaplarına ve peygamberlerine inanmıştır. \"Onun peygamberlerinden hiçbiri arasında ayrım yapmayız\" (derler). Ve şöyle derler: \"İşittik ve itaat ettik. Bağışlamanı dileriz ey Rabbimiz! Dönüş sanadır.\"",
        "fr": "Le Messager a cru en ce qu'on a fait descendre vers lui venant de son Seigneur, et aussi les croyants : tous ont cru en Allah, en Ses Anges, à Ses Livres et en Ses Messagers. « Nous ne faisons aucune distinction entre Ses Messagers. » Et ils ont dit : « Nous avons entendu et obéi. Seigneur, Ton pardon ! C'est vers Toi que est la destine. »",
        "ja": "使徒は自分の主から自分に下されたものを信じ、信者たちも同様である。皆、アッラー、御使いたち、御経典たち、御使いたちを信じている。「我々は彼の御使いたちの誰のことも区別しない。」そして彼らは言う。「我々は聞き、従いました。主よ、あなたの赦しを！ そしてあなたのところへこそ帰還するのです。」",
        "ko": "사도는 주님으로부터 자신에게 계시된 것을 믿었으며, 믿는 이들도 그러하더라. 모두가 하느님과 그분의 천사들과 그분의 계시들과 그분의 사도들을 믿나니, “우리는 그분의 사도들 중 어느 누구도 차별하지 않노라” 하더라. 그들은 또한 말하더라. “우리는 듣고 복종하옵니다. 우리 주님이시여, 저희에게 용서를 베푸소서! 돌아갈 곳은 오직 당신뿐이옵니다.”",
        "pt": "O Mensageiro creu no que lhe foi reveledo por seu Senhor, bem como os fiéis. Todos creram em Allah, em Seus anjos, em Seus livros e em Seus mensageiros. \"Não fazemos distinção alguma entre Seus mensageiros\". E disseram: \"Ouvimos e obedecemos. Pedimos Teu perdão, ó nosso Senhor! E a Ti é o retorno.\""
    },
    "k13": {
        "de": "Al-Baqarah (Vers 285)",
        "tr": "Bakara Suresi (285. Ayet)",
        "fr": "Al-Baqarah (Verset 285)",
        "ja": "アル・バカラ（第285節）",
        "ko": "알바카라 (285절)",
        "pt": "Al-Baqarah (Versículo 285)"
    },
    "k14": {
        "de": "Allah erlegt keiner Seele mehr auf, als sie zu leisten vermag. Ihr kommt zu Gute, was sie erworben hat, und über sie kommt, was sie verschuldet hat. „Unser Herr! Belange uns nicht, wenn wir vergessen oder einen Fehler begehen! Unser Herr! Erlege uns keine Last auf, wie Du sie denjenigen auferlegt hast, die vor uns waren! Unser Herr! Lade uns nicht das auf, wofür wir keine Kraft haben! Und verzeihe uns, vergib uns und erbarme Dich unser! Du bist unser Schutzherr; so verhilf uns zum Sieg über das ungläubige Volk.“",
        "tr": "Allah hiç kimseye gücünün yettiğinden başkasını yüklemez. Kazandığı iyilik kendi lehine, yaptığı kötülük de aleyhinedir. \"Ey Rabbimiz! Unutur veya hata edersek bizi sorumlu tutma. Ey Rabbimiz! Bizden öncekilere yüklediğin gibi bize de ağır yük yükleme. Ey Rabbimiz! Bize gücümüzün yetmediği işler de yükleme! Bizi affet, bizi bağışla, bize merhamet et! Sen bizim Mevlâmızsın. Kafirler topluluğuna karşı bize yardım et.\"",
        "fr": "Allah n'impose à aucune âme une charge supérieure à sa capacité. Elle sera récompensée du bien qu'elle avrà acquis, et punie du mal qu'elle aura commis. « Seigneur ! Ne nous ￼châtie pas s'il nous arrive d'oublier ou de commettre une erreur. Seigneur ! Ne nous charge pas d'un fardeau lourd comme Tu l'as chargé sur ceux qui ont vécu avant nous. Seigneur ! Ne nous impose pas ce que nous ne pouvons supporter. Efface nos fautes, pardonne-nous et fais-nous miséricorde. Tu es notre Maître, accorde-nous donc la victoire sur le peuple des mécréants. »",
        "ja": "アッラーはどの魂にも、その能力以上のものを課されない。それが稼いだ善行は它のもの、それが犯した悪行も它のものである。「我らの主よ、もし我らが忘れ、あるいは過ちを犯したとしても、我らを咎めないでください！ 我らの主よ、かつて我ら以前の人々に課されたような重荷を、我らに課さないでください！ 我らの主よ、我らが力のないものを我らに負わせないでください！ そして我らを赦し、我らを宥し、我らに慈悲をおかけください。あなたは我らの保護者でいらっしゃる。ですから、不信仰な人々の民に対して我らに勝利をお授けください。」",
        "ko": "하느님께서는 어떠한 영혼에게도 그 역량 이상의 것을 부과하지 않으시니라. 그것이 얻은 선은 그것의 것이요, 그것이 저지른 악 또한 그것의 것이라. “우리 주님이시여! 저희가 잊거나 실수를 하더라도 저희를 벌하지 마옵소서. 우리 주님이시여! 저희 이전의 이들에게 지우셨던 무거운 짐을 저희에게 지우지 마옵소서. 우리 주님이시여! 저희가 감당할 수 없는 것을 저희에게 지우지 마옵소서. 저희를 용서하시고, 저희의 죄를 씻어 주시며, 저희에게 자비를 베푸소서! 당신은 저희의 보호자이시니, 불신자들의 무리를 상대로 저희에게 승리를 주소서.”",
        "pt": "Allah não impõe a nenhuma alma senão o que ela pode suportar. Caberá a ela o bem que houver kasado, e contra ela o mal que houver cometido. \"Senhor nosso! Não nos condenes se nos esquecermos ou errarmos. Senhor nosso! Não nos imponhas um fardo pesado como o que impusestes aos que nos precederam. Senhor nosso! Não nos carregues com o que não temos força para suportar. Perdoa-nos, absolve-nos e tem piedade de nós! Tu és o nosso Protetor; concede-nos, pois, a vitória sobre o povo incrédulo.\""
    },
    "k15": {
        "de": "Al-Baqarah (Vers 286)",
        "tr": "Bakara Suresi (286. Ayet)",
        "fr": "Al-Baqarah (Verset 286)",
        "ja": "アル・バカラ（第286節）",
        "ko": "알바카라 (286절)",
        "pt": "Al-Baqarah (Versículo 286)"
    },
    "k16": {
        "de": "Alif-Laam-Miim. Allah – es gibt keinen Gott außer Ihm, dem Lebendigen, dem Beständigen.",
        "tr": "Elif. Lam. Mim. Kendisinden başka ilah olmayan Allah, Hayy'dır, Kayyum'dur.",
        "fr": "Alif, Lam, Mim. Allah ! Point de divinité à part Lui, le Vivant, Celui qui subsiste par Lui-même.",
        "ja": "アリフ・ラーム・ミーム。アッラー、祂のほかに神はなく、常に生き続け、すべてを支えたまう方であられる。",
        "ko": "알리프 람 미음. 하느님 외에는 신이 없으니, 그분은 살아 계시며 만물을 꼿꼿이 지키시는 분이시라.",
        "pt": "Alif, Lam, Mim. Allah! Não há divindade senão Ele, o Vivente, o Sustentador de tudo."
    },
    "k17": {
        "de": "Ali 'Imran (Verses 1-2)",
        "tr": "Ali İmran Suresi (1-2. Ayetler)",
        "fr": "Ali 'Imran (Versets 1-2)",
        "ja": "アール・イムラーン（第1〜2節）",
        "ko": "알이므란 (1-2절)",
        "pt": "Ali 'Imran (Versículos 1-2)"
    },
    "k18": {
        "de": "Und (alle) Gesichter werden vor dem Lebendigen, dem Beständigen demütig sein; und fürwahr enttäuscht sein wird, wer Unrecht aufgeladen hat.",
        "tr": "Bütün yüzler Hayy ve Kayyum olan Allah'a boyun eğmiştir. Haksızlık yüklenen kişi ise muhakkak hüsrana uğramıştır.",
        "fr": "Et les visages s'humilieront devant le Vivant, Celui qui subsiste par Lui-même. Et sera certes perdue toute âme chargée d'injustice.",
        "ja": "そしてすべての顔は、常に生き続け、すべてを支えたまう方の前に謙虚にうなだれる。不正を背負った者は、本当に失敗するのだ。",
        "ko": "그리고 모든 얼굴들은 살아 계시며 만물을 지키시는 분 앞에서 겸손히 낮아지리니, 불의를 짊어진 자는 진실로 파멸하리라.",
        "pt": "E os rostos se curvarão diante do Vivente, o Sustentador de tudo. E estará irremediavelmente perdido todo aquele que carregar consigo a injustiça."
    },
    "k19": {
        "de": "Taha (Vers 111)",
        "tr": "Taha Suresi (111. Ayet)",
        "fr": "Taha (Verset 111)",
        "ja": "ター・ハー（第111節）",
        "ko": "타하 (111절)",
        "pt": "Taha (Versículo 111)"
    }
}

print(json.dumps(data, ensure_ascii=False, indent=2))
