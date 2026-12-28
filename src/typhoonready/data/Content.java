package typhoonready.data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import typhoonready.models.Choice;
import static typhoonready.models.Conditions.when;
import typhoonready.models.Event;
import typhoonready.models.Item;
import typhoonready.models.Task;
import typhoonready.models.Variant;

/**
 * All game text and educational content (English, with a Filipino touch), stored as plain data.
 *
 * Sources the content follows: PAGASA (TCWS 2022 scheme, rainfall and storm-surge warnings),
 * NDRRMC/OCD household preparedness and go-bag guidance, DOH (leptospirosis, dengue 4S,
 * safe water, CO poisoning), DSWD (DAFAC), and RA 10121 (LGU-led pre-emptive and forced evacuation).
 *
 * Every event, item, task and hazard is plain data here. EventLibrary and Conditions decide
 * what applies, so new scenarios can be added without touching the game code.
 */
public final class Content {
    private Content() {
    }

    // --------------------------------------------------------------------------- ITEMS
    public static List<Item> items() {
        List<Item> items = new ArrayList<>();
        items.add(new Item("water", "Drinking water", 150, "12 L: enough for 1 person for 3 days (~4 L per person per day).", true, null, "essential"));
        items.add(new Item("food", "Canned goods", 350, "Ready-to-eat food for 2 people for 3 days. Can opener included.", true, null, "essential"));
        items.add(new Item("meds", "Maintenance meds", 600, "Lola's medicine for a few days, with a copy of her prescription.", true, "meds", "essential"));
        items.add(new Item("flashlight", "Flashlight", 250, "The safest light during a brownout. Much better than candles.", true, null, "essential"));
        items.add(new Item("batteries", "Batteries", 120, "Spare batteries for the flashlight and radio.", true, null, "essential"));
        items.add(new Item("radio", "Battery radio", 450, "For PAGASA and LGU updates even without power or internet.", true, null, "essential"));
        items.add(new Item("firstaid", "First-aid kit", 400, "Bandages, antiseptic, gauze, scissors and paracetamol.", true, null, "essential"));
        items.add(new Item("powerbank", "Powerbank", 700, "Keeps your phone charged for 911 calls and official updates.", true, null, "optional"));
        items.add(new Item("docs", "Docs pouch", 20, "Waterproof ziplock for IDs, birth certificates, land titles and insurance.", true, null, "essential"));
        items.add(new Item("whistle", "Whistle", 30, "Calls rescuers if you get trapped. It carries farther than shouting.", true, null, "essential"));
        items.add(new Item("hygiene", "Hygiene kit", 200, "Soap, alcohol, face masks, toothbrushes and sanitary pads.", true, null, "essential"));
        items.add(new Item("milk", "Milk & diapers", 500, "Milk, clean bottles and diapers for Baby.", true, "infant", "essential"));
        items.add(new Item("petfood", "Pet food & leash", 180, "Food and a leash so Bantay can come along when you evacuate.", true, "pet", "essential"));
        items.add(new Item("rope", "Rope", 150, "For tying down the roof and anything the wind could blow away.", false, null, "optional"));
        items.add(new Item("tarp", "Trapal (tarp)", 250, "Covers holes in the roof or makes a quick shelter.", false, null, "optional"));
        items.add(new Item("plywood", "Plywood", 550, "Covers windows against flying debris.", false, null, "optional"));
        items.add(new Item("candles", "Candles", 50, "Cheap, but a common cause of house fires during brownouts.", false, null, "optional"));
        items.add(new Item("junk", "Chichirya & soda", 300, "Tasty, but low in nutrition and makes you thirsty.", false, null, "waste"));
        return items;
    }

    // --------------------------------------------------------------------------- TASKS
    public static List<Task> tasks() {
        List<Task> tasks = new ArrayList<>();
        tasks.add(new Task("bulletin", "Listen to the PAGASA bulletin", 1, "Learn the storm's track, strength, signal and rainfall/storm-surge warnings from an OFFICIAL source.", null));
        tasks.add(new Task("evac_route", "Find the evac center and route", 1, "Ask the barangay where the evacuation center is and the safest way to get there.", null));
        tasks.add(new Task("tie_roof", "Tie down and secure the roof", 3, "Nail and tie down loose GI sheets (yero) so the wind can't rip them off.", "rope"));
        tasks.add(new Task("cover_windows", "Board up windows with plywood", 2, "Protects against broken glass and flying debris.", "plywood"));
        tasks.add(new Task("raise_items", "Raise appliances and belongings", 2, "Move the ref, TV, documents and rice to a high place.", null));
        tasks.add(new Task("charge", "Charge phone and powerbank", 1, "Full charge before the brownout hits.", null));
        tasks.add(new Task("docs_pack", "Ziplock the documents", 1, "Put important papers in a waterproof container and add them to the go-bag.", "docs"));
        tasks.add(new Task("clear_drain", "Clear the drains and gutters", 2, "So rainwater flows away instead of flooding around the house.", null));
        tasks.add(new Task("trim_trees", "Trim weak tree branches", 2, "Branches can snap and hit the house or the power lines.", null));
        tasks.add(new Task("fill_water", "Store water for cleaning", 1, "Fill the drum and pails for cleaning and the CR (not for drinking).", null));
        tasks.add(new Task("check_slope", "Inspect the ground and walls", 1, "Look for cracks in the ground or walls and leaning trees or posts.", null));
        return tasks;
    }

    // --------------------------------------------------------------------------- EVENTS
    // when: conditions (see models/Conditions)
    // effects: safety, morale, supplies, health (all), resource, h:<role>, water_level
    public static List<Event> events() {
        List<Event> events = new ArrayList<>();

        // ============================ BEFORE ============================
        events.add(new Event("b_fake", "before", 10, "Viral post in the group chat",
                "Someone forwarded this to the family GC: \"BREAKING: Signal No. 5 na daw sa buong Luzon, may tsunami pa! SHARE NOW!\" The post has no source.")
                .kind("info").priority(1)
                .choice(new Choice("Ask in the GC who posted it first, and wait until someone confirms it.", "ok",
                        "Asking about the source is a start, but a group chat is not an official source. Go straight to PAGASA, NDRRMC or your LGU.").effect("safety", -3))
                .choice(new Choice("Forward it to relatives in the province just in case. Better safe than sorry.", "bad",
                        "\"Just in case\" sharing is exactly how fake news spreads. False alarms cause panic and make people ignore real warnings later.").tip("Before sharing: Who is the source? Is it official? When was it posted?").effect("morale", -10))
                .choice(new Choice("Check PAGASA's official page or a radio bulletin, then reply in the GC with what PAGASA actually says.", "good",
                        "Only get warnings from PAGASA, NDRRMC and your LGU, and correct misinformation calmly with the official source.").tip("Typhoons don't cause tsunamis (earthquakes usually do). The real coastal danger during a typhoon is storm surge.").effect("morale", 5).effect("safety", 5))
                .choice(new Choice("Don't share it, but start packing for a tsunami evacuation to be safe.", "ok",
                        "Not spreading it is right, but acting on fake information wastes precious time. Verify first, then prepare for the REAL threat.").effect("safety", -3)));
        events.add(new Event("r_b_tasks", "before", 15, "Only a few hours left",
                "Signal No. {signal} is up and time is short. Drag the tasks into order, from TOP priority to LOWEST. Every task is useful; only the order matters.")
                .priority(1)
                .rankItem("Get the latest PAGASA bulletin and LGU advisory",
                        "Everything else depends on knowing the threat and whether evacuation is coming.")
                .rankItem("Pack the go-bag (water, meds, documents, flashlight)",
                        "If you must leave suddenly, the go-bag is what keeps the family alive.")
                .rankItem("Charge the phones and the powerbank",
                        "Power usually goes out early; a charged phone is your line to rescuers.")
                .rankItem("Tie down the roof and bring loose things inside",
                        "Protects the house and prevents flying debris, but property comes after people.")
                .rankItem("Sweep the yard and buy extra snacks",
                        "Nice to have, but it does not affect anyone's safety.")
                .rankLesson("Information first, then what keeps people alive if you must leave quickly, then communication, then protecting the house. Comfort comes last.",
                        "When time is short, ask: \"Will this matter if we have to evacuate in 10 minutes?\"")
                .rankEffect("safety", 5).rankEffect("morale", 5));
        events.add(new Event("b_plan", "before", 20, "Family emergency plan",
                "While preparing, Nanay asks: \"What if we get separated while evacuating?\"")
                .kind("info").priority(1)
                .choice(new Choice("Save everyone's numbers in each phone and agree to call each other if separated.", "ok",
                        "Phones die, get wet, and networks go down during typhoons. Numbers written on paper and a fixed meeting point are more reliable.").effect("safety", -3))
                .choice(new Choice("Agree to meet back at the house once the storm has passed.", "bad",
                        "The house may be flooded, damaged or unreachable. The meeting point should be a safe place like the evac center, and the plan must cover DURING the storm too.").effect("safety", -8).effect("morale", -3))
                .choice(new Choice("Nanay and Tatay plan it together and brief the kids only if it becomes necessary.", "ok",
                        "If you get separated, EVERY member must already know the plan, not just the parents.").effect("safety", -3))
                .choice(new Choice("Set the evac center as the meeting point, write the key numbers on paper for everyone, and give each person a task.", "good",
                        "A family emergency plan (meeting place, contact list, everyone's role) is a core part of household preparedness.").tip("Write the numbers on paper. A phone can run out of battery or get wet.").effect("morale", 10).effect("safety", 5)));
        events.add(new Event("r_b_gobag", "before", 25, "The go-bag is almost full",
                "There's room for only a few more things. Drag them into order, from MOST important to pack to LEAST.")
                .priority(1)
                .rankItem("Maintenance medicines and the first-aid kit",
                        "Medicine is hard to replace during a disaster and missing doses can be life-threatening.")
                .rankItem("IDs and documents in a ziplock",
                        "You need them for relief, DAFAC registration, banks and replacing lost papers.")
                .rankItem("Flashlight and whistle",
                        "Light and a way to call rescuers if you're trapped or it's dark.")
                .rankItem("An extra set of clothes",
                        "Dry clothes help prevent illness, but the evac center can usually help with these.")
                .rankItem("Phone accessories and earphones",
                        "Convenient, but the least critical of the five.")
                .rankLesson("Pack what is life-saving and hard to replace first (medicine, documents), then tools that help you survive or get rescued, then comfort items.",
                        "Check the go-bag every rainy season: replace expired medicine and food, and test the flashlight.")
                .rankEffect("safety", 5));
        events.add(new Event("b_preemptive", "before", 30, "Pre-emptive evacuation",
                "The barangay goes house to house: \"Pre-emptive evacuation po for senior citizens, PWDs, pregnant women and small children in high-risk areas. Please go to {evac_center} while the weather is still okay.\"")
                .kind("alert").priority(1)
                .when(when().needsAny("elderly", "infant", "pwd"))
                .choice(new Choice("Wait until the signal is raised to No. 3 before moving them.", "bad",
                        "Pre-emptive evacuation happens BEFORE conditions get worse. By then, roads may be flooded and moving seniors and babies is far riskier.").effect("safety", -10))
                .choice(new Choice("Bring them to a relative's house on higher ground instead, and tell the barangay.", "ok",
                        "Staying with relatives in a truly SAFE area is acceptable if you go now and the barangay knows, but you lose the center's relief and medical support.").effect("safety", 5).setFlags("vulnerable_evacuated"))
                .choice(new Choice("Bring the vulnerable family members now, with their medicine, milk and belongings.", "good",
                        "LGUs do pre-emptive evacuation BEFORE the danger arrives, so the elderly, PWDs and children can evacuate safely and calmly.").tip("Evacuating is harder and more dangerous once the wind is strong and the flood is high.").effect("safety", 10).effect("morale", 5).setFlags("vulnerable_evacuated"))
                .choice(new Choice("Lola says the center is too crowded, so you respect her wish and stay together at home.", "bad",
                        "Being uncomfortable is better than getting hurt. Explain the risk calmly; staying together at home keeps everyone in danger.").effect("safety", -10).effect("morale", -3)));
        events.add(new Event("b_surge", "before", 40, "Storm Surge Warning",
                "PAGASA issued a Storm Surge Warning for your coast: the sea could rise 2–3 meters. Your kapitbahay says: \"Tara, let's go watch the waves!\"")
                .kind("alert").priority(1)
                .when(when().locations("coastal"))
                .choice(new Choice("Watch from the seawall instead. It's high enough to be safe.", "bad",
                        "Storm surge can overtop seawalls, and waves sweep people off them. Many surge deaths are onlookers.").effect("safety", -15))
                .choice(new Choice("Stay home and move the valuables up to the loft of the stilt house.", "ok",
                        "Raising things helps with minor flooding, but a 2–3 meter surge with waves can destroy a stilt house. The family must be ready to leave.").effect("safety", -5))
                .choice(new Choice("Wait to see if the water reaches the house; warnings are often exaggerated.", "bad",
                        "Storm surge rises within minutes. By the time it reaches the house, evacuating is much more dangerous.").effect("safety", -12))
                .choice(new Choice("Stay off the shore and get the family ready to move inland as soon as the LGU says so.", "good",
                        "A storm surge is a sudden rise of the sea pushed in by a typhoon. It is one of the deadliest dangers, as seen in Typhoon Yolanda (2013).").tip("Evacuate to higher ground, away from the sea, when the LGU orders it.").effect("safety", 10)));
        events.add(new Event("b_river", "before", 40, "River at 2nd alarm",
                "The LGU announced that the river is at 2nd alarm and still rising. Your house is just a few steps from the riverbank.")
                .kind("alert").priority(1)
                .when(when().locations("riverside"))
                .choice(new Choice("Have Kuya check the riverbank every hour and report back.", "bad",
                        "The riverbank can collapse or the current can sweep him away. The LGU and PAGASA already monitor river levels; listen to them.").effect("safety", -15))
                .choice(new Choice("Raise belongings, check the go-bag, and be ready to leave the moment evacuation is announced.", "good",
                        "In many LGUs (e.g. Marikina), the 2nd alarm means prepare to evacuate. At the 3rd alarm, it's forced evacuation.").tip("Learn your LGU's alarm-level system and what to do at each level.").effect("safety", 10))
                .choice(new Choice("Move everything to the 2nd floor and plan to ride it out upstairs.", "ok",
                        "Raising belongings is good, but upper floors can be cut off by deep, fast floods. Be ready to evacuate when it's announced.").effect("safety", -3))
                .choice(new Choice("Wait for the 3rd alarm before doing anything; it might not rise that high.", "ok",
                        "It's better to be ready before it gets there. River water can rise very fast.").effect("safety", -5)));
        events.add(new Event("b_slide", "before", 40, "Landslide advisory",
                "PAGASA and MGB warn of a high chance of rain-induced landslides in your sitio because of nonstop heavy rain.")
                .kind("alert").priority(1)
                .when(when().locations("hillside"))
                .choice(new Choice("Dig a deeper drainage canal up the slope before the rain gets heavier.", "bad",
                        "Digging into a rain-soaked slope can trigger the very landslide you fear. Leave slope work for the dry season.").effect("safety", -12))
                .choice(new Choice("Learn the warning signs (new cracks, leaning trees or posts, muddy creek water, rumbling) and get ready to evacuate.", "good",
                        "These signs can mean a landslide is coming. Recognizing them saves lives.").tip("MGB geohazard maps show if your area is landslide-prone.").effect("safety", 10))
                .choice(new Choice("The house has survived 20 years of storms, so stay but keep the go-bag by the door.", "ok",
                        "A ready go-bag is good, but past luck doesn't predict landslides. Nonstop rain saturates the soil differently each time.").effect("safety", -5))
                .choice(new Choice("Cut down the big trees on the slope above the house so they can't fall on it.", "bad",
                        "Tree roots help hold the slope together. Cutting them during heavy rain is dangerous and weakens the slope.").effect("safety", -10)));
        events.add(new Event("b_boat", "before", 45, "One last fishing trip?",
                "There's a Gale Warning at sea. Tatay says: \"One more trip so we have money for supplies.\"")
                .kind("alert").priority(2)
                .when(when().locations("coastal"))
                .choice(new Choice("Let him go, but only close to shore where the waves are smaller.", "bad",
                        "Near-shore waters during a Gale Warning have breaking waves and strong currents; small boats capsize there too.").effect("safety", -12).effect("h:tatay", -10))
                .choice(new Choice("Pull the banca up onto the beach and leave it there.", "ok",
                        "Better than sailing, but storm surge can carry it off and smash it into houses. Tie it down securely or move it inland.").effect("safety", -3))
                .choice(new Choice("Don't go out. Tie the banca down securely and move it away from the shoreline.", "good",
                        "During a Gale Warning, small boats are in danger from big waves.").effect("safety", 10))
                .choice(new Choice("Let him go early in the morning, before the wind picks up.", "bad",
                        "Weather can change within hours. Many fishermen go missing during typhoons because they still go out. No catch is worth a life.").effect("safety", -15).effect("h:tatay", -15)));

        // ============================ DURING ============================
        events.add(new Event("d_brownout", "during", 10, "Brownout!",
                "The power suddenly goes out. It's dark inside the house and raining hard outside.")
                .kind("alert").priority(1)
                .choice(new Choice("Light the old kerosene lamp (gasera) and hang it by the window.", "bad",
                        "Open flames near curtains and in wind are a top cause of house fires during typhoons.").effect("safety", -8))
                .choice(new Choice("Light a candle in a glass holder on the table and keep an eye on it.", "ok",
                        "Many fires during typhoons start from candles. If you must use one, never leave it unattended and keep it away from things that burn.").effect("safety", -3).requires("item:candles"))
                .choice(new Choice("Use the flashlight.", "good",
                        "A flashlight is the safest light during a brownout.").tip("Keep the flashlight somewhere easy to reach, with spare batteries.").effect("morale", 5).requires("item:flashlight"))
                .choice(new Choice("Use your phone's flashlight for now.", "ok",
                        "It works, but it drains the battery you need for emergency calls and updates.").effect("supplies", -5).setFlags("phone_low")));
        events.add(new Event("d_updates", "during", 20, "How do you get news?",
                "No power and a weak signal. You need to know if {typhoon} is still getting stronger.")
                .kind("info").priority(2)
                .choice(new Choice("Wait for the barangay to announce changes on the megaphone.", "ok",
                        "The barangay will announce evacuations, but you'll miss the storm's track and signal updates.").effect("safety", -3))
                .choice(new Choice("Use the charged phone to check official updates now and then.", "ok",
                        "Good, if you save battery: check only now and then, and only official sources.").effect("safety", 3).requiresAny("item:powerbank", "task:charge"))
                .choice(new Choice("Run next door to the sari-sari store where people are listening to the news.", "bad",
                        "Even a short run in strong wind can get you hit by flying debris.").effect("safety", -10).effect("health", -5))
                .choice(new Choice("Listen to the battery radio for PAGASA and LGU updates.", "good",
                        "A battery radio works without power or internet, which is why it's on the go-bag checklist.").effect("morale", 5).effect("safety", 5).requires("item:radio")));
        events.add(new Event("r_d_phone", "during", 22, "Phone at 20%",
                "Your phone is down to 20% and there's no power. Drag these uses into order, from MOST important to LEAST.")
                .priority(2)
                .rankItem("Keep enough charge to call or text for rescue",
                        "If things get worse, this is the one use you cannot do without.")
                .rankItem("Check official PAGASA / LGU updates",
                        "Knowing when to evacuate is the next most life-saving use.")
                .rankItem("Text relatives that the family is safe",
                        "Keeps them from worrying, and a short text uses little battery.")
                .rankItem("Take photos of the damage",
                        "Useful later for assistance, but it can wait until it's safe.")
                .rankItem("Browse social media",
                        "Drains the battery fastest and may spread unverified news.")
                .rankLesson("Battery is a lifeline in a typhoon: save it for emergencies and official information first.",
                        "Turn on battery saver, lower the brightness, and switch off data when you're not checking updates.")
                .rankEffect("safety", 5));
        events.add(new Event("d_debris", "during", 30, "Flying GI sheets!",
                "The wind is getting stronger. You hear loud bangs as GI sheets (yero) and branches fly off the neighbors' houses.")
                .kind("danger").priority(1)
                .choice(new Choice("Stay in the living room, but close the curtains so glass can't fly in.", "ok",
                        "Curtains help a little, but the living room usually has the most windows. Move to the strongest interior room.").effect("safety", -2))
                .choice(new Choice("Quickly tie down your own loose yero before it hits a neighbor.", "bad",
                        "Never go outside in strong wind. Flying GI sheets are as sharp and dangerous as knives.").effect("safety", -10).effect("h:tatay", -20))
                .choice(new Choice("Move everyone to the strongest interior room, away from windows and glass.", "good",
                        "Flying debris is one of the main causes of injuries during typhoons. Stay inside and away from windows.").effect("safety", 10))
                .choice(new Choice("Tape big X's on the windows with masking tape.", "bad",
                        "Tape does NOT stop glass from breaking; it can even make bigger, heavier shards. Stay away from windows instead.").effect("safety", -5).effect("health", -3)));
        events.add(new Event("d_roof", "during", 35, "The roof is lifting!",
                "The roof wasn't tied down, so the GI sheets above you are lifting and rattling.")
                .kind("danger").priority(1)
                .when(when().unlessTasks("tie_roof").minSignal(2))
                .choice(new Choice("Open the windows a little so the pressure inside can equalize.", "bad",
                        "That's a myth. Opening windows lets the wind in and can actually help lift the roof off. Keep doors and windows closed.").effect("safety", -8).setFlags("roof_damaged"))
                .choice(new Choice("Stay in the room but cover everyone with blankets and pillows.", "ok",
                        "Covering up helps against falling bits, but you're still right under the lifting roof. Move to an interior room.").effect("safety", -2).effect("supplies", -10).setFlags("roof_damaged"))
                .choice(new Choice("Move to an interior room or under a sturdy table, and get ready to evacuate.", "good",
                        "Protect your head and body first.").tip("Next time: tie down the roof and nail loose GI sheets BEFORE the typhoon arrives.").effect("safety", 5).effect("supplies", -10).setFlags("roof_damaged"))
                .choice(new Choice("Climb up and nail the loosest sheets down before it gets worse.", "bad",
                        "Many people get hurt or fall while fixing roofs during a typhoon.").effect("safety", -15).effect("h:tatay", -25).setFlags("roof_damaged")));
        events.add(new Event("d_window", "during", 36, "The window shattered!",
                "The window glass burst from the wind. Rain is pouring in and there's broken glass on the floor.")
                .kind("danger").priority(2)
                .when(when().unlessTasks("cover_windows").minSignal(3))
                .choice(new Choice("Push a cabinet against the broken window to block the wind.", "bad",
                        "Standing at a broken window in strong wind exposes you to flying glass and debris.").effect("health", -8).effect("safety", -5))
                .choice(new Choice("Hang a thick blanket over the opening and keep everyone in that room.", "ok",
                        "Blocking the rain helps, but the wind can still blow more glass and debris in. Leave that room and close the door.").effect("health", -3))
                .choice(new Choice("Clean up the glass right away so no one steps on it.", "bad",
                        "Put on shoes or tsinelas first and wait for the wind to die down. Cuts can get infected.").effect("health", -10))
                .choice(new Choice("Move everyone to another room, put on tsinelas, and close that room's door.", "good",
                        "Avoid the broken glass and the path of the wind.").tip("Windows can be covered with plywood or storm shutters before the typhoon. Masking tape does NOT stop glass from breaking.").effect("safety", 5)));
        events.add(new Event("d_flood", "during", 40, "Floodwater is coming in!",
                "The water inside the house is already ankle-deep and still rising.")
                .kind("danger").priority(1)
                .when(when().locations("riverside", "coastal"))
                .variant(new Variant(when().unlessTasks("raise_items"), "The appliances weren't raised, so the ref and TV are already soaked.").effect("supplies", -15).effect("resource", -10).effect("water_level", 0.25))
                .variant(new Variant(when().ifTasks("raise_items"), "Good thing you raised the appliances yesterday, so they're safe.").effect("morale", 5).effect("water_level", 0.25))
                .choice(new Choice("Unplug the appliances one by one, starting with those nearest the water.", "ok",
                        "Unplugging helps, but reaching for outlets close to the water is risky. Switching off the main breaker cuts everything at once.").effect("safety", -3))
                .choice(new Choice("Carry the appliances upstairs first, then deal with the power.", "bad",
                        "Water and electricity together can cause electrocution. Cut the power before moving anything.").effect("safety", -15).effect("health", -10))
                .choice(new Choice("Switch off the main breaker while the panel is still dry, then get ready to leave.", "good",
                        "Switch off the main circuit breaker before water reaches the outlets. Never touch it if you're wet or standing in water.").effect("safety", 10))
                .choice(new Choice("Wade out to move the motorcycle to higher ground before it's ruined.", "bad",
                        "Just 15 cm (6 inches) of rushing water can knock you down. No vehicle is worth a life.").effect("safety", -10).effect("h:tatay", -15).setFlags("waded")));
        events.add(new Event("d_slide", "during", 42, "Rumbling from the mountain",
                "You hear rumbling through the rain. The creek is suddenly muddy and fast, and there's a new crack behind the house.")
                .kind("danger").priority(1)
                .when(when().locations("hillside").unlessFlags("evacuated"))
                .choice(new Choice("Call the barangay and wait for them to confirm before leaving.", "bad",
                        "Reporting is good, but do it WHILE evacuating. With these signs there may be only minutes.").effect("safety", -10))
                .choice(new Choice("Move the family to the room farthest from the slope.", "ok",
                        "Better than nothing, but rumbling, a muddy creek and new cracks mean a landslide may be imminent. Leave now.").effect("safety", -8))
                .choice(new Choice("Evacuate now with the family and the go-bag, away from the slope and the creek.", "good",
                        "These are landslide warning signs. Don't wait for the ground to collapse before evacuating.").effect("safety", 15).setFlags("evacuated"))
                .choice(new Choice("Check the creek to see how fast the mud is moving.", "bad",
                        "The creek and the foot of the slope are where mud and rocks rush down (debris flow).").effect("safety", -20).effect("health", -15)));
        events.add(new Event("d_surge", "during", 44, "The sea is rising!",
                "The sea is rising fast and the waves are already reaching the house's posts.")
                .kind("danger").priority(1)
                .when(when().locations("coastal").minSignal(3).unlessFlags("evacuated"))
                .variant(new Variant(when(), "").effect("water_level", 0.3))
                .choice(new Choice("Go to the neighbor's two-storey concrete house nearby.", "ok",
                        "Going up a sturdy building is a last resort if you can't get out. If there's still time, moving inland to the evac center is safer.").effect("safety", 3))
                .choice(new Choice("Evacuate now, inland, to high ground or the evacuation center.", "good",
                        "Get away from the sea and up to high ground. Storm surge rises fast.").effect("safety", 15).setFlags("evacuated"))
                .choice(new Choice("Climb into the stilt house's loft; the water should stay below it.", "bad",
                        "Storm surge can rise several meters, with powerful waves that destroy houses.").effect("safety", -20).effect("health", -10).setFlags("refused_evac"))
                .choice(new Choice("Wait for the next big wave to pass, then run for it.", "bad",
                        "Surge water keeps rising between waves and the current is strong. Every minute of waiting makes it more dangerous.").effect("safety", -12).effect("health", -5)));
        events.add(new Event("d_flash", "during", 44, "Rushing flood in the street",
                "The road to {evac_center} has knee-deep rushing water.")
                .kind("danger").priority(1)
                .when(when().locations("riverside").unlessFlags("evacuated"))
                .variant(new Variant(when().ifTasks("evac_route"), "You know an alternate route through higher streets.").effect("safety", 5).effect("water_level", 0.2))
                .variant(new Variant(when().unlessTasks("evac_route"), "You don't know if there's another way.").effect("water_level", 0.2))
                .choice(new Choice("Cross slowly, using a stick to test the ground in front of you.", "bad",
                        "A stick helps find holes, but knee-deep RUSHING water can still knock you over. Don't cross moving water.").effect("safety", -15).effect("health", -5).setFlags("waded"))
                .choice(new Choice("Wait at the doorway for the water to go down a little.", "ok",
                        "Not crossing is right, but waiting at ground level is risky while the river rises. Take a higher route or go upstairs.").effect("safety", -3))
                .choice(new Choice("Cross together, with everyone holding hands.", "bad",
                        "Even knee-deep water can sweep away the elderly and children.").effect("safety", -20).effect("health", -10).setFlags("waded"))
                .choice(new Choice("Don't cross. Take the higher route, or go up to the 2nd floor and call for rescue.", "good",
                        "\"Turn around, don't drown.\" Rushing water can hide holes, open manholes or live wires.").effect("safety", 10)));
        events.add(new Event("d_pet", "during", 48, "What about Bantay?",
                "You're getting ready to evacuate. Bantay is barking and terrified.")
                .kind("info").priority(1)
                .when(when().needsAny("pet").unlessFlags("evacuated"))
                .choice(new Choice("Untie him so he can find high ground on his own.", "bad",
                        "Loose pets get lost, hurt or drowned in floods. Bring him, or leave him indoors somewhere high.").effect("morale", -8).effect("h:dog", -20))
                .choice(new Choice("Bring Bantay on a leash, with food and water.", "good",
                        "Bring pets when you evacuate whenever possible, with a leash or cage, food and water.").effect("morale", 10).requires("item:petfood"))
                .choice(new Choice("Leave him inside, in a high part of the house, with plenty of food and water.", "ok",
                        "Only do this if you really can't bring him. Never tie a pet up outside during a typhoon.").effect("morale", -5))
                .choice(new Choice("Tie him up in the yard so he doesn't run off while you're away.", "bad",
                        "A tied-up pet can't escape floods or flying debris.").effect("morale", -15).effect("h:dog", -40)));
        events.add(new Event("r_d_leave", "during", 49, "Leaving the house",
                "The barangay says you may have to evacuate any minute. Drag these actions into order, from FIRST to LAST.")
                .priority(1)
                .when(when().unlessFlags("evacuated", "refused_evac"))
                .rankItem("Make sure every family member is together and ready",
                        "People first: no one should be left behind or wandering off.")
                .rankItem("Grab the go-bag",
                        "It holds the water, medicine and documents you'll need.")
                .rankItem("Switch off the main breaker and close the LPG tank",
                        "Prevents fires and electrocution while you're gone.")
                .rankItem("Lock the doors and windows",
                        "Protects your things, but only after the family and utilities are handled.")
                .rankItem("Text relatives where you're going",
                        "Do it once you're on the way or at the center.")
                .rankLesson("People first, then the go-bag, then make the house safe, then secure it, then inform others.",
                        "Practice this order with the family so it's automatic when the real call comes.")
                .rankEffect("safety", 5).rankEffect("morale", 3));
        events.add(new Event("d_forced", "during", 50, "Forced evacuation!",
                "The Barangay Captain announces on the megaphone: \"{forced_reason} Forced evacuation na po! Everyone go to {evac_center}!\"")
                .kind("danger").priority(1)
                .when(when().unlessFlags("evacuated", "refused_evac"))
                .variant(new Variant(when().unlessTasks("evac_route"), "(You still don't know the safest route, so you'll walk longer in the rain.)").effect("safety", -5))
                .variant(new Variant(when().gobagEmpty(true), "(Your go-bag is still empty!)").effect("morale", -5))
                .choice(new Choice("Send the family ahead; Tatay follows after securing the house.", "ok",
                        "Better than everyone staying, but families get separated this way and the last one out faces the worst conditions. Go together.").effect("safety", 5).effect("h:tatay", -5).setFlags("evacuated"))
                .choice(new Choice("Stay behind to guard the house from looters.", "bad",
                        "Lives can't be replaced, but things can. Tanods and police also patrol evacuated areas.").effect("safety", -20).setFlags("refused_evac"))
                .choice(new Choice("Grab the go-bag and evacuate with the whole family along the planned route.", "good",
                        "When it's forced evacuation, follow right away. Under RA 10121, LGUs can enforce pre-emptive and forced evacuation for residents' safety.").tip("Before leaving, turn off the main switch, close the gas and lock the house.").effect("safety", 15).setFlags("evacuated"))
                .choice(new Choice("Go up to the roof with supplies and wait there; it's above the water.", "bad",
                        "The roof is dangerous because of wind and lightning. It's only a LAST resort once you're trapped.").effect("safety", -15).effect("health", -10).setFlags("refused_evac")));
        events.add(new Event("d_trapped", "during", 55, "You're trapped!",
                "Things got worse. The water is chest-deep (or the ground behind the house is collapsing), and you can't get out safely.")
                .kind("danger").priority(2)
                .when(when().ifFlags("refused_evac").unlessFlags("evacuated"))
                .variant(new Variant(when(), "").effect("water_level", 0.3))
                .choice(new Choice("Wave a white cloth or a light from the window.", "ok",
                        "It helps rescuers see you, but it's faster with a whistle or a charged phone.").effect("safety", -5).setFlags("evacuated", "rescued"))
                .choice(new Choice("Go to the highest safe spot and blow the whistle to call rescuers.", "good",
                        "A whistle can be heard from far away, and it doesn't tire you out like shouting.").effect("safety", 5).requires("item:whistle").setFlags("evacuated", "rescued"))
                .choice(new Choice("Swim for the neighbor's house across the current.", "bad",
                        "The current carries debris, live wires and contamination. Many people drown making this choice.").effect("health", -30).effect("safety", -20).setFlags("waded", "evacuated"))
                .choice(new Choice("Call 911 or the local rescue hotline on the charged phone.", "good",
                        "Clearly give your address, how many people are with you, and whether there's a senior, PWD or child.").effect("safety", 5).requiresAny("item:powerbank", "task:charge").setFlags("evacuated", "rescued")));
        events.add(new Event("d_eye", "during", 60, "Suddenly it's quiet…",
                "The wind suddenly dies down and the rain stops. A neighbor shouts: \"Tapos na yata ang bagyo!\"")
                .kind("calm").priority(2)
                .when(when().minSignal(4))
                .choice(new Choice("Quickly fix the roof while it's calm; it'll only take 15 minutes.", "bad",
                        "This may be the eye of the typhoon. The strongest winds return suddenly from the other direction.").effect("safety", -15).effect("h:tatay", -10))
                .choice(new Choice("Stay inside but open the doors and windows to air out the house.", "ok",
                        "Staying in is right, but the wind will return suddenly. Keep everything closed until the official all-clear.").effect("safety", -3))
                .choice(new Choice("Go out briefly to check on the neighbors and the damage.", "bad",
                        "The wind comes back suddenly after the eye, and many people outside get hit at this moment.").effect("safety", -15).effect("health", -10))
                .choice(new Choice("Stay inside with everything closed; this might be the 'eye' of the typhoon.", "good",
                        "In the eye of a strong typhoon it's calm for a while, then the strongest winds return from the other direction.").tip("Wait for the official notice that the typhoon has passed.").effect("safety", 10)));
        events.add(new Event("d_center", "during", 65, "At the evacuation center",
                "The evacuation center is crowded. People are coughing, and water and CRs are limited.")
                .kind("info").priority(2)
                .when(when().ifFlags("evacuated"))
                .variant(new Variant(when().unlessItems("hygiene"), "You didn't bring a hygiene kit, so you have to borrow one.").effect("health", -5))
                .choice(new Choice("Find a quiet corner, let the family rest, and register in the morning.", "ok",
                        "Rest matters, but register as soon as you arrive so relief and missing-person searches include your family.").effect("morale", -2))
                .choice(new Choice("Register with the camp manager, wear face masks and follow the center's rules.", "good",
                        "Registering makes sure your family is counted and reached by relief. Good hygiene stops disease from spreading in crowded places.").effect("morale", 5).effect("health", 5))
                .choice(new Choice("Go home once the rain eases so everyone can sleep properly.", "bad",
                        "It's still dangerous outside. Wait for the LGU's notice before going home.").effect("safety", -15))
                .choice(new Choice("Stay, but skip registering since you'll only be there one night.", "ok",
                        "If you're not registered, your family may be left out of relief and of searches for missing people.").effect("morale", -5)));
        events.add(new Event("d_hungry", "during", 66, "The family is hungry",
                "It's been hours without power, and everyone is hungry.")
                .kind("info").priority(3)
                .when(when().unlessFlags("evacuated"))
                .choice(new Choice("Grill fish on the charcoal stove inside, with the door closed against the rain.", "bad",
                        "Charcoal and gas in a closed space give off carbon monoxide (CO), which has no smell but can kill.").effect("health", -20).effect("safety", -10))
                .choice(new Choice("Cook rice on the LPG stove with a window slightly open.", "ok",
                        "Usually fine with ventilation, but check for gas leaks and never leave the flame. Ready-to-eat food is safer and saves time.").effect("morale", 3))
                .choice(new Choice("Eat the canned goods or ready-to-eat food you prepared.", "good",
                        "Ready-to-eat food doesn't need cooking, so it's safe even during a brownout.").effect("morale", 10).effect("supplies", -5).requires("item:food").consumes("food"))
                .choice(new Choice("Eat the chichirya and soft drinks.", "ok",
                        "It fills the stomach but has little nutrition and makes you thirsty. Canned goods and water are better.").effect("morale", 3).requires("item:junk").consumes("junk")));
        events.add(new Event("d_wound", "during", 70, "Tatay is hurt!",
                "While moving things, Tatay stepped on a rusty nail.")
                .kind("alert").priority(2)
                .choice(new Choice("It's a small puncture: dab it with alcohol and leave it open to dry.", "ok",
                        "Alcohol helps, but a rusty-nail puncture needs washing, covering, and a check for an anti-tetanus shot.").effect("h:tatay", -5))
                .choice(new Choice("Rub on coffee grounds or crushed leaves to stop the bleeding, like the neighbor says.", "bad",
                        "These can cause infection. Clean water, soap and a bandage are what's needed.").effect("h:tatay", -15))
                .choice(new Choice("Wash with clean water and soap, apply antiseptic and a bandage, and plan a tetanus check.", "good",
                        "Clean and cover the wound. After the typhoon, see a doctor in case an anti-tetanus shot is needed.").effect("h:tatay", 5).requires("item:firstaid"))
                .choice(new Choice("Wash it with water and wrap it in a clean cloth.", "ok",
                        "Better than nothing, but antiseptic and a sterile bandage are safer.").effect("h:tatay", -5)));
        events.add(new Event("d_meds", "during", 75, "Time for Lola's medicine",
                "Lola takes maintenance medicine for hypertension. She's getting dizzy because her dose is overdue.")
                .kind("alert").priority(1)
                .when(when().needsAny("meds"))
                .choice(new Choice("Give her half a dose so the supply lasts longer.", "bad",
                        "Never change the dose without a doctor's advice. A lower dose may not control her blood pressure.").effect("h:lola", -15).requires("item:meds"))
                .choice(new Choice("Have her rest, drink water, and call the barangay health worker for advice.", "ok",
                        "Getting advice is sensible, but she still needs her dose. Maintenance meds belong in the go-bag.").effect("h:lola", -5))
                .choice(new Choice("Give her the usual dose from the meds you packed.", "good",
                        "Pack a few days' supply of maintenance meds in the go-bag, with a copy of the prescription.").effect("h:lola", 10).requires("item:meds"))
                .choice(new Choice("Skip it for tonight and buy more once the stores open.", "bad",
                        "Missing maintenance meds can cause complications, especially under the stress of a typhoon.").effect("h:lola", -30)));
        events.add(new Event("d_baby", "during", 76, "Baby is crying",
                "Baby is hungry and needs a diaper change.")
                .kind("alert").priority(1)
                .when(when().needsAny("infant"))
                .choice(new Choice("Mix the formula with water that was boiled and cooled.", "good",
                        "Boiled and cooled water is safe for formula when bottled water isn't available. Clean the bottle too.").effect("h:baby", 8).requires("item:milk"))
                .choice(new Choice("Use clear rainwater straight from the drum; it looks clean.", "bad",
                        "Water can be contaminated during typhoons even when it looks clear, and cause diarrhea in babies.").effect("h:baby", -25))
                .choice(new Choice("Make milk with clean bottled water, and change the diaper.", "good",
                        "Babies need clean water and clean bottles. If possible, breastfeeding is the safest.").effect("h:baby", 10).requires("item:milk", "item:water"))
                .choice(new Choice("Ask a neighbor for some milk and diapers.", "ok",
                        "That can work, but the family should have its own supplies for the baby.").effect("h:baby", -5).effect("morale", -5)));
        events.add(new Event("d_water", "during", 80, "Everyone is thirsty",
                "There's been no tap water for hours, and what comes out is muddy.")
                .kind("info").priority(2)
                .choice(new Choice("Collect rainwater from the roof gutter and drink it.", "bad",
                        "Roof runoff picks up dirt, bird droppings and rust. Boil or disinfect it first.").effect("health", -10))
                .choice(new Choice("Boil water for at least 2 minutes in a well-ventilated spot.", "ok",
                        "Boiling works, but it uses fuel and time. Stored drinking water is better.").effect("supplies", -3))
                .choice(new Choice("Let the tap water settle, then drink the clear part on top.", "bad",
                        "Settling removes mud, not germs. Floodwater can contaminate pipes.").effect("health", -15))
                .choice(new Choice("Drink the stored bottled water and ration it.", "good",
                        "Store ~4 L of water per person per day, for at least 3 days.").effect("supplies", -5).effect("health", 5).requires("item:water").consumes("water")));

        // ============================ AFTER ============================
        events.add(new Event("a_return", "after", 10, "Can we go home now?",
                "The rain has stopped and the sun is out. The family wants to go home, but the LGU hasn't announced anything yet.")
                .kind("calm").priority(1)
                .when(when().ifFlags("evacuated"))
                .choice(new Choice("Wait for the LGU or MDRRMO to say it's safe to return.", "good",
                        "There may be fallen posts, cracked roads or more flooding coming. The LGU inspects the area before giving the go-signal.").effect("safety", 10))
                .choice(new Choice("Go home right away because it's sunny.", "bad",
                        "Sunny doesn't mean safe. Floods, live wires and weak structures are still dangerous.").effect("safety", -10))
                .choice(new Choice("Tatay goes home first to check, together with a barangay tanod.", "ok",
                        "Better with an official along, but still wait for the official notice.").effect("safety", -3)));
        events.add(new Event("a_cracks", "after", 15, "Cracks in the wall and ground",
                "When you get home, there's a big crack in the back wall and a post on the slope is leaning.")
                .kind("alert").priority(1)
                .when(when().locations("hillside"))
                .choice(new Choice("Don't move back in yet. Report it to the barangay or MDRRMO so an engineer can inspect it.", "good",
                        "Cracks and leaning posts can mean the ground is still moving.").effect("safety", 10))
                .choice(new Choice("Patch the crack with cement and move back in.", "bad",
                        "A patch doesn't fix moving ground. The house could collapse.").effect("safety", -15)));
        events.add(new Event("a_wade", "after", 20, "Still flooded on the road",
                "The road home is still flooded up to your shins. The water is dark and smells bad.")
                .kind("alert").priority(2)
                .when(when().locations("riverside", "coastal"))
                .choice(new Choice("Avoid wading. If you really must, wear boots and wash right after.", "good",
                        "Floodwater can carry rat urine (which causes leptospirosis), sewage and sharp objects.").effect("safety", 5))
                .choice(new Choice("Wade in tsinelas because it's shallow anyway.", "bad",
                        "Leptospira enters through wounds and skin soaked in water for a long time.").effect("health", -10).setFlags("waded")));
        events.add(new Event("a_lepto", "after", 25, "You waded through floodwater",
                "Some of you waded through floodwater. No symptoms yet, but Nanay is worried.")
                .kind("alert").priority(1)
                .when(when().ifFlags("waded"))
                .choice(new Choice("See the health center right away for the right medicine or prophylaxis.", "good",
                        "The health center gives the right advice and medicine to people exposed to floodwater. Leptospirosis symptoms include fever, muscle pain (especially in the calves) and yellowing skin.").tip("Don't self-medicate. Only a doctor should prescribe.").effect("health", 10))
                .choice(new Choice("Take the neighbor's leftover antibiotics.", "bad",
                        "The medicine and dose may be wrong. Only a doctor should give it.").effect("health", -10))
                .choice(new Choice("No need, since there are no symptoms.", "bad",
                        "Leptospirosis symptoms can appear days to weeks after exposure. It's better to act early.").effect("health", -15)));
        events.add(new Event("a_power", "after", 30, "Turn the power back on?",
                "You're home. The floor and some outlets are still wet, but Kuya wants to switch the main breaker back on.")
                .kind("alert").priority(1)
                .choice(new Choice("Not yet. Have a licensed electrician check the wet wiring and appliances first.", "good",
                        "Wet wiring can short-circuit and cause electrocution or fire.").effect("safety", 10))
                .choice(new Choice("Turn it on now because it's hot and you need the electric fan.", "bad",
                        "Never turn the power on while the wiring or appliances are wet.").effect("safety", -15).effect("health", -10)));
        events.add(new Event("r_a_home", "after", 35, "Back home: what first?",
                "The LGU says you can go home. Drag these into order, from FIRST to LAST.")
                .priority(1)
                .rankItem("Check everyone for injuries and treat or report them",
                        "People first. Hidden injuries and wounds from floodwater need early care.")
                .rankItem("Look for structural damage before going inside",
                        "Cracks, sagging roofs and leaning walls can collapse on you.")
                .rankItem("Report downed wires and other hazards to the barangay",
                        "Protects your family and your neighbors from electrocution and accidents.")
                .rankItem("Take photos of the damage for assistance",
                        "Needed for DAFAC and other help, before you clean up.")
                .rankItem("Clean up and dry out your belongings",
                        "Important, but only once the house is confirmed safe.")
                .rankLesson("Recovery follows the same rule as preparing: people first, then make sure the place is safe, then document, then clean.",
                        "Wear boots and gloves when cleaning, and keep children away from debris and floodwater.")
                .rankEffect("safety", 5).rankEffect("morale", 3));
        events.add(new Event("a_fridge", "after", 40, "What's in the ref",
                "Two days without power. The ulam and meat in the ref smell sour.")
                .kind("info").priority(3)
                .choice(new Choice("Throw out the spoiled food. 'When in doubt, throw it out.'", "good",
                        "Food that has stayed unrefrigerated too long can cause food poisoning.").effect("health", 5))
                .choice(new Choice("Just reheat it well and eat it so it's not wasted.", "bad",
                        "Heating doesn't destroy every toxin made by bacteria.").effect("health", -15)));
        events.add(new Event("a_water", "after", 45, "Drinking water",
                "Tap water is back, but it's still cloudy.")
                .kind("info").priority(2)
                .choice(new Choice("Bring it to a rolling boil for at least 2 minutes, or use bottled water until the water district says it's safe.", "good",
                        "Boiling kills most germs that cause diarrhea, typhoid and cholera.").effect("health", 5))
                .choice(new Choice("Filter it through a clean cloth and drink it.", "bad",
                        "Filtering removes mud, but not bacteria and viruses.").effect("health", -10))
                .choice(new Choice("Drink it right away since it comes from the tap.", "bad",
                        "Water lines can be contaminated after a typhoon and flood.").effect("health", -15)));
        events.add(new Event("a_generator", "after", 50, "Borrowed generator",
                "A relative lent you a generator while the power is out. It's still drizzling outside.")
                .kind("alert").priority(2)
                .when(when().minSignal(3))
                .choice(new Choice("Put it outside, under a roof, away from windows, doors and vents.", "good",
                        "Generators give off carbon monoxide (CO), which is colorless and odorless but deadly inside a house or garage.").effect("safety", 10))
                .choice(new Choice("Put it in the kitchen so it doesn't get wet.", "bad",
                        "CO poisoning is one of the causes of death AFTER a typhoon.").effect("health", -25)));
        events.add(new Event("a_dengue", "after", 60, "Standing water",
                "There's standing water in old tires, pots and cans around the house, and the mosquitoes are multiplying.")
                .kind("info").priority(2)
                .choice(new Choice("Dump the standing water and clean up the surroundings.", "good",
                        "This is part of DOH's 4S against dengue: Search and destroy (mosquito breeding sites), Self-protection, Seek early consultation, and Support fogging or spraying during outbreaks.").effect("health", 5))
                .choice(new Choice("Leave it; it'll dry up eventually.", "bad",
                        "Dengue mosquitoes lay eggs in standing water and can multiply within days.").effect("health", -10)));
        events.add(new Event("a_relief", "after", 70, "Help and relief",
                "Part of your house was damaged and supplies are running low.")
                .kind("calm").priority(2)
                .choice(new Choice("Take photos of the damage, report it to the barangay, and register for DSWD's DAFAC.", "good",
                        "The DAFAC (Disaster Assistance Family Access Card) is what DSWD and LGUs use to identify and reach families who need help.").effect("morale", 10))
                .choice(new Choice("Just wait for relief to arrive at your house.", "ok",
                        "Help arrives faster if you're registered and in touch with the barangay.").effect("morale", -3))
                .choice(new Choice("Line up again and again to get more relief packs.", "bad",
                        "Relief is limited. Fair distribution helps the whole community.").effect("morale", -5).effect("resource", -10)));
        events.add(new Event("a_restock", "after", 75, "Leftover supplies",
                "You still have some canned goods, water and batteries. What will you do?")
                .kind("calm").priority(3)
                .choice(new Choice("Take inventory, use what's about to expire first, and restock the go-bag for the next typhoon.", "good",
                        "Preparedness never stops. Check the go-bag before rainy season starts and a few times a year.").effect("resource", 10).effect("morale", 5))
                .choice(new Choice("Share some with a kapitbahay who has nothing, and keep enough for the family.", "good",
                        "Bayanihan! Communities that help each other recover faster.").effect("morale", 10))
                .choice(new Choice("Throw it all away because the typhoon is over.", "bad",
                        "Sayang! It's still usable, and the Philippines usually gets many typhoons every year.").effect("resource", -15)));
        return events;
    }

    // --------------------------------------------------------------------------- HAZARD HUNT
    public record Hazard(String name, String info) {
    }

    public static final Map<String, Hazard> HAZARDS = new LinkedHashMap<>();

    static {
        HAZARDS.put("wire", new Hazard("Downed power line",
                "Treat every downed wire as LIVE. Stay at least ~10 meters away and report it to the electric cooperative or Meralco."));
        HAZARDS.put("flood", new Hazard("Contaminated floodwater",
                "It may carry leptospira, sewage and sharp objects. Avoid wading, and see a doctor if you were exposed."));
        HAZARDS.put("debris", new Hazard("GI sheets and nails",
                "Sharp, rusty debris can cause wounds and tetanus. Wear gloves and shoes when cleaning up."));
        HAZARDS.put("tire", new Hazard("Water in an old tire",
                "A breeding site for dengue mosquitoes. Dump the water (Search and destroy)."));
        HAZARDS.put("tree", new Hazard("Leaning tree",
                "A tree with loosened roots can fall. Stay away and report it to the barangay."));
        HAZARDS.put("crack", new Hazard("Cracked wall",
                "The structure may be weak. Have an engineer inspect it before living there again."));
        HAZARDS.put("slide", new Hazard("Collapsed slope",
                "The ground can collapse again. Stay away and wait for clearance from the MDRRMO or MGB."));
    }

    // --------------------------------------------------------------------------- HAZARD CHECK
    /**
     * Something the player can inspect after the typhoon. Real hazards and harmless look-alikes share
     * neutral labels, so the player has to read the description and decide.
     */
    public record Spot(String id, String label, boolean hazardous, String look, String info) {
    }

    public static final Map<String, Spot> SPOTS = new LinkedHashMap<>();

    private static void spot(String id, String label, boolean hazardous, String look, String info) {
        SPOTS.put(id, new Spot(id, label, hazardous, look, info));
    }

    static {
        // --- real hazards ---
        spot("wire", "Cable by the post", true,
                "A black cable droops from the post. One end lies across the wet ground near the path. It isn't sparking or making any sound.",
                "Treat every fallen wire as LIVE, even if it's quiet. Wet ground can carry current. Stay ~10 meters away and report it to the electric cooperative or Meralco.");
        spot("flood", "Water on the path", true,
                "Brown water still covers the path to the gate. It's calm and looks only ankle-deep, but you can't see the bottom.",
                "Murky floodwater can hide open manholes and sharp debris, and may carry leptospira from rat urine. Avoid wading.");
        spot("debris", "GI sheets in the yard", true,
                "A few GI sheets lie where they landed in the yard, edges bent up. Some still have nails in them.",
                "Loose sheets with exposed nails cause cuts and tetanus. Wear gloves and boots, pull out nails, and stack the sheets away from walkways.");
        spot("tire", "Old tire by the fence", true,
                "An old tire lies on its side by the fence. A little rainwater has collected inside the rim.",
                "Even a little water in a tire is enough for dengue mosquitoes to breed. Dump it, and store tires upright or covered.");
        spot("tree", "Tall tree", true,
                "A tall tree near the house. The trunk tilts slightly toward the roof and the soil at its base looks lifted on one side.",
                "Lifted soil means the roots have loosened. The tree can fall without warning. Stay away and report it to the barangay.");
        spot("crack", "Wall", true,
                "A diagonal crack runs from the corner of the window. It's wide enough to slip a coin into.",
                "Diagonal cracks from window or door corners can mean the structure has shifted. Have an engineer inspect it before living there again.");
        spot("slide", "Slope behind the house", true,
                "Fresh soil and a few rocks have slid down to the foot of the slope. There's a bare patch where grass used to be.",
                "A slope that just failed can fail again, especially with more rain. Stay away and wait for clearance from the MDRRMO or MGB.");
        spot("drum", "Water drum", true,
                "A blue drum of rainwater by the wall. The lid is off, and tiny things are wriggling near the surface.",
                "Those are mosquito larvae (kiti-kiti). Uncovered water containers breed dengue mosquitoes. Empty and scrub it, then keep it covered.");
        // --- safe look-alikes ---
        spot("s-cable", "Cable by the post", false,
                "A black cable runs from the post to the house. It sags a little, but it's still clamped at both ends, well above head height.",
                "An intact service cable still held by its clamps is normal. The danger is a wire that has fallen or is touching the ground or water.");
        spot("s-puddle", "Water on the path", false,
                "A thin layer of clear rainwater on the concrete. You can see the surface underneath, and it's draining into the canal grate.",
                "Shallow, clear water on a surface you can see is low risk. Murky water, or water you can't see the bottom of, is the real danger.");
        spot("s-sheets", "GI sheets in the yard", false,
                "GI sheets stacked flat against the wall and tied with rope. The nails were pulled out and kept in a can.",
                "Stacked, tied sheets with the nails removed are safely stored and can be reused for repairs.");
        spot("s-planter", "Old tire by the fence", false,
                "An old tire by the fence, filled to the rim with soil and planted with kangkong.",
                "A tire filled with soil can't hold standing water, so mosquitoes can't breed in it. Reusing it as a planter is fine.");
        spot("s-tree", "Young tree", false,
                "A young tree tied to a bamboo stake. It lost some leaves, but it stands straight and the soil around it is flat.",
                "Losing leaves is normal after strong wind. A straight trunk with undisturbed soil means the roots held.");
        spot("s-wall", "Wall", false,
                "Thin, web-like lines in the paint near the corner. The family says they were there long before the typhoon.",
                "Fine hairline cracks in paint or plaster are usually cosmetic. Watch for NEW, wide, or diagonal cracks instead.");
        spot("s-gabion", "Slope behind the house", false,
                "A rock-filled wire basket wall at the foot of the slope. It's intact, and grass is growing over it.",
                "This is a gabion, a retaining wall that helps hold the slope. An intact one is doing its job.");
        spot("s-drum", "Water drum", false,
                "A blue drum of stored water by the wall, with the lid closed tightly and a cup hanging beside it.",
                "A tightly covered water container keeps mosquitoes out. That's exactly how stored water should be kept.");
    }

    // --------------------------------------------------------------------------- HOW TO PLAY
    public record HowToPage(String title, List<String> lines) {
    }

    public static final List<HowToPage> HOWTO_PAGES = List.of(
            new HowToPage("Your mission", List.of(
                    "A typhoon is coming! You'll help prepare and protect your family.",
                    "The game has three stages: BEFORE, DURING and AFTER the typhoon.",
                    "After every decision, you'll learn why it was right or wrong, plus a tip you can use in real life.",
                    "Every game is different depending on the location, the typhoon's strength and the family, so try different combinations!")),
            new HowToPage("Stage 1: BEFORE the typhoon", List.of(
                    "Buy supplies with a limited budget. Left-click to buy, right-click to return.",
                    "Some questions ask you to DRAG answers into order, from top to lowest priority. All the answers are valid; the order is scored.",
                    "Choose prep tasks. Each task takes hours, and you get fewer hours when the signal is higher.",
                    "Pack the go-bag. When you evacuate, only what's in the go-bag comes with you!",
                    "Items your family needs are marked with a star.")),
            new HowToPage("Stages 2 and 3: DURING and AFTER", List.of(
                    "During the typhoon, emergencies will pop up. Choose an action with the mouse or the 1–4 keys.",
                    "Some choices are locked (padlock) when you're missing supplies or preparation.",
                    "After the typhoon, inspect things around the house and decide: HAZARDOUS or SAFE? Some look-alikes are harmless.",
                    "Watch Safety, Health, Supplies and Morale. If a family member is seriously hurt, the game is over.")),
            new HowToPage("PAGASA Wind Signals and scoring", List.of(
                    "TCWS #1: 39–61 km/h (36 h lead)   ·   #2: 62–88 km/h (24 h)   ·   #3: 89–117 km/h (18 h)",
                    "TCWS #4: 118–184 km/h (12 h)   ·   #5: ≥185 km/h (12 h)",
                    "Rainfall warnings:  Yellow 7.5–15 mm/h  ·  Orange 15–30 mm/h  ·  Red >30 mm/h",
                    "Score: Preparedness 25% + Decision-Making 30% + Resource Mgmt 15% + Safety 30%.",
                    "At the end you get an Evaluation: the percentage of good responses across the whole game.",
                    "Controls: Mouse · 1–4 for choices · Enter to continue · Esc for menu · F11 for fullscreen")));
}
