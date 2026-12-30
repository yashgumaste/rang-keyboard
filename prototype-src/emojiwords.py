"""Builds android/keyboard/assets/emoji-words.txt, the emojis offered for a typed word.
Needs the npm package unicode-emoji-json unpacked in a folder. Usage: python3 emojiwords.py <folder>/data-by-emoji.json

Each line is an emoji list, best first, a tab, and the words it goes with. _ joins two words. The lists are written by hand below. Emojis whose
whole name is one or two plain words ("Pizza", "Hot dog") are added when their words have no list yet.
"""
import json, pathlib, re, sys

HAND = """
😂 🤣 😆|lol haha hahaha hahahaha lmao rofl funny hilarious hehe laughing laugh joke jokes mazak mazaa majak hasu
😊 😀 🙂|happy smile smiling glad khush khushi anand pleased
❤️ 😍 🥰|love loved loving pyaar pyar prem ishq mohabbat i_love love_you ily
😘 💋 😚|kiss kisses muah mwah pappi
🥺 💔 😢|miss missing miss_you yaad athavan
😢 😭 😞|sad crying cry cried tears dukhi rona upset vait
😡 😠 🤬|angry anger gussa furious raag ragavla rage
😴 💤 🥱|sleep sleepy sleeping tired asleep neend nind zop bored boring nap
🙏 😊 💐|thanks thank_you thankyou thx ty dhanyavaad dhanyawad dhanyavad shukriya aabhar abhar thankful grateful
🙏|please namaste namaskar namaskaar pls plz pray prayer prayers praying blessings blessed bless amen
🙏 😔|sorry maaf maafi apologies apologize forgive
👍 👌 ✅|ok okay okk okie yes haan theek thik barobar sure agreed done perfect alright cool
👎 ❌ 🙅|no nope nahi nako never reject
👏 🎉 🙌|congratulations congrats bravo abhinandan badhai badhaai mubarak well_done clap applause proud
🎂 🎉 🥳|birthday bday happy_birthday hbd cake janamdin vadhdivas vaadhdivas
🎉 🥳 🎊|party celebrate celebration celebrating yay hurray hooray anniversary new_year
🪔 ✨ 🎆|diwali deepavali dipawali deepawali
🎨 🌈 💦|holi colour colours color colors rang
🙏 🐘|ganpati ganesh bappa ganapati ganeshotsav morya
🌙 ✨ 🕌|eid ramadan ramzan
🎄 🎅 🎁|christmas xmas santa
🎃 👻|halloween
🎁 🎀|gift gifts present surprise
☀️ 🌅 😊|good_morning morning subah sakal suprabhat shubh_sakal gm
🌙 😴 ✨|good_night night gn shubh_ratri raat ratri goodnight
👋 😊|hi hello hey hii hiii bye goodbye helo
💪 🔥|strong strength gym workout exercise fitness power
🏋️ 💪|weights deadlift squat squats lifting
🔥 💯|fire lit hot awesome amazing jabardast zabardast bhari kadak aag
🤩 😍 ✨|wow beautiful gorgeous stunning sundar khubsurat pretty lovely mast
😮 😲 🤯|omg shocked surprised shocking what_the unbelievable
🤔 🧐|think thinking hmm hmmm wonder confused maybe doubt vichar
🤦 😅|facepalm oops silly pagal veda oh_no
🤷 🤔|idk dunno whatever mahit_nahi pata_nahi
😎 🕶️|swag sunglasses goggles
😉|wink
🤗 🫂|hug hugs jhappi mithi
🤞 🍀|luck good_luck lucky all_the_best hope fingers_crossed
🤒 🤧 💊|sick ill fever bukhar tap unwell cold flu bimar
💊 🏥|medicine medicines tablet tablets pill pills dawai aushadh
🏥 🚑|hospital ambulance
👨‍⚕️ 🩺|doctor doctors
🤕 🩹|hurt injury injured pain
🤢 🤮|vomit nausea gross yuck disgusting
👻 😱|ghost bhoot scary scared horror darr
😱 😨|fear afraid terrified
🙈 😳|shy embarrassed blush sharam
🥵 ☀️ 🌡️|garmi summer unhala heat
🥶 ❄️ 🧣|winter freezing thand thandi hivala
🌧️ ☔ ⛈️|rain raining rainy baarish barish paus monsoon
☂️ ☔|umbrella chhatri
⛈️ ⚡|storm thunder lightning
❄️ ⛄|snow snowing
☀️ 🌞|sun sunny suraj surya dhoop
🌙 🌕|moon chand chandra
⭐ ✨ 🌟|star stars tara
🌈|rainbow
☁️|cloud clouds cloudy
🌊 🏖️|beach sea ocean samudra wave waves goa
🏔️ ⛰️|mountain mountains hill hills trek trekking pahad dongar hiking
🌳 🌲 🌴|tree trees forest jungle zhad ped
🌹 🌸 💐|flower flowers phool phul rose
🌱 🪴|plant plants
🍕|pizza pizzas
🍔 🍟|burger burgers mcdonalds
🍟|fries chips
🍽️ 😋 🍛|food khana jevan jevlis dinner lunch hungry bhook bhuk eat eating meal bhookh
🍳 🍞 ☕|breakfast nashta nashtaa
😋 🤤|yummy tasty delicious swadisht chavisht
🍗 🐔|chicken murgi
🍛 🥘|biryani curry sabzi bhaji thali
🍚|rice bhaat chawal bhat
🫓|roti chapati paratha naan poli bhakri
🍜 🍝|noodles maggi ramen pasta
🍝|spaghetti
🥟|momos momo dumplings samosa
🥪|sandwich sandwiches
🥗|salad
🍣|sushi
🌮|taco tacos
🌯|burrito wrap roll
🍦 🍨|ice_cream icecream kulfi
🍫|chocolate chocolates
🍬 🍭 🍩|sweets mithai candy sweet
🍿 🎬|popcorn
🥚|egg eggs anda ande
🍞|bread pav
🧀|cheese paneer
🥛|milk doodh dudh
☕ 🍵|chai chaha tea coffee cafe kaapi starbucks
💧 🚰|water paani pani
🥤 🧃|juice drink drinks coke pepsi
🍺 🍻 🥂|beer beers cheers daaru daru
🍷 🥂|wine
🍾 🥂|champagne
🥭|mango mangoes aam amba
🍎|apple apples seb
🍌|banana bananas kela
🍊|orange oranges santra
🍇|grapes
🍉|watermelon
🍓|strawberry strawberries
🍍|pineapple
🍋|lemon nimbu limbu
🥥|coconut nariyal naral
🍅|tomato tomatoes tamatar
🧅|onion onions kanda pyaz
🥔|potato potatoes aloo batata
🌶️ 🥵|spicy chilli chili mirchi teekha tikhat
🚗 🛣️|car cars drive driving gaadi gadi traffic
🚕 🚖|cab taxi uber ola
🛺|auto rickshaw riksha
🚌|bus buses
🚆 🚉|train trains railway metro station local
🏍️ 🛵|bike motorcycle scooter scooty activa
🚲|bicycle cycle cycling
✈️ 🛫 🧳|flight flights airport travel travelling traveling plane fly flying
🧳 ✈️ 🏖️|trip vacation holiday holidays chutti sutti tour
⛽|petrol fuel diesel
🗺️ 📍|map maps location address patta direction directions
🏠 🏡|home house ghar ghari
🏢 💼|office work working job kaam meeting
💼|business interview
🏫 📚|school college class classes shala
📚 📖|book books study studying read reading padhai abhyas kitab pustak
📝 ✍️|exam exams test homework notes note write writing pariksha assignment
🎓|graduation graduate degree
💻 🖥️|laptop computer code coding pc programming
🐛|bug bugs
🤖|robot ai bot
📱|phone mobile cellphone whatsapp
📞 📱|call calling calls phone_call
📧 📩|email emails mail
📷 📸|photo photos camera picture pictures pic pics selfie
🎥 📹|video videos
🎬 🍿 🎥|movie movies film films cinema netflix pikchar
📺|tv television
🎵 🎶 🎧|music song songs gaana gana gaane spotify
🎤|sing singing karaoke
💃 🕺|dance dancing nach naach
🎸|guitar
🎮|game games gaming ps5 xbox pubg
🏏|cricket ipl batting bowling
⚽|football soccer
🏸|badminton
🎾|tennis
🏀|basketball
♟️|chess
🏊|swim swimming
🏃 💨|run running jog late hurry jaldi lavkar
🚶|walk walking
🧘|yoga meditation meditate
🏆 🥇|win winner won champion trophy victory jeet jinklo
💰 💵 💸|money cash paisa paise salary pay payment rich expensive mehenga
🏦|bank
🛍️ 🛒|shopping shop buy
🛒|grocery groceries kirana market bazaar
📦 🚚|delivery parcel package order amazon courier
⏰ ⌚|time alarm clock wake
⏳|wait waiting ruko thamb
📅 🗓️|date calendar schedule appointment
💡|idea ideas
❓ 🤔|question questions
✅|yess completed finished
❌|wrong cancel cancelled
⚠️|warning careful caution
🔒 🔑|lock locked password
🔑|key keys chavi
🚿|shower bath bathing
🧹|clean cleaning
👶 🍼|baby babies
👩‍👧 ❤️|mom mummy mother maa aai mumma
👨‍👧 ❤️|dad papa father baba
👪 ❤️|family parivar kutumb
👫 🤝 💛|friend friends dost mitra maitrin friendship bff
👑|king queen raja rani
💍 👰 🤵|wedding marriage married engagement engaged shaadi shadi lagna
💕 🥰|crush girlfriend boyfriend
💔 😢|heartbroken breakup heartbreak
🐶 🐕|dog dogs puppy kutta kutra
🐱 🐈|cat cats kitten billi manjar
🐯 🐅|tiger vagh sher
🦁|lion
🐘|elephant hathi hatti
🐄 🐮|cow cows gaay gai
🐒 🐵|monkey bandar makad
🐟 🐠|fish machli masa
🐦|bird birds
🦋|butterfly
🐍|snake saap
🦟|mosquito mosquitoes machhar
🇮🇳|india bharat hindustan indian jai_hind
👕 👗|clothes kapde dress shirt
👟|shoes
💇 ✂️|haircut
💅|nails
💯 🔥|hundred best
✌️ 🕊️|peace shanti
🤝|deal agree
🤐 🤫|secret quiet shh chup
😏|smirk
🙄|annoyed annoying
😇 👼|angel innocent
😈 👿|devil evil
🤡|clown
💩|poop
☠️ 💀|skull
🚀|rocket launch launched
🌍 🌏|world earth duniya jag
"""
words = {}
for l in HAND.strip().split("\n"):
    e, ws = l.split("|")
    for w in ws.split():
        words.setdefault(w, e)
for e, x in json.load(open(sys.argv[1], encoding="utf-8")).items():
    n = x["name"].lower().replace("’", "'")
    if x["group"] in ("Animals & Nature", "Food & Drink", "Travel & Places", "Activities", "Objects") and re.fullmatch(r"[a-z]{3,}( [a-z]+)?", n) and n not in ("pick", "label", "hook", "clamp", "memo", "briefs"):
        words.setdefault(n.replace(" ", "_"), e)
rows = {}
for w, e in words.items():
    rows.setdefault(e, []).append(w)
p = pathlib.Path(__file__).parent.parent / "android/keyboard/assets/emoji-words.txt"
p.write_text("".join(e + "\t" + " ".join(w) + "\n" for e, w in rows.items()), encoding="utf-8")
print(len(words), "words", p.stat().st_size, "bytes")
