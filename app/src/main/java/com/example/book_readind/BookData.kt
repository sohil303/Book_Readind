package com.example.book_readind

import android.content.Context
import androidx.core.content.edit
import com.example.book_readind.R

data class ReadingPage(
    val pageNumber: Int,
    val chapterTitle: String,
    val paragraph1: String,
    val paragraph2: String,
    val illustrationRes: Int? = null,
    val illustrationCaption: String? = null,
    val paragraph3: String? = null,
    val paragraph4: String? = null
)

data class BookModel(
    val id: String,
    val title: String,
    val author: String,
    val rating: Double,
    val reviewCount: String,
    val pagesCount: Int,
    val language: String,
    val fileSize: String,
    val coverResId: Int,
    val description: String,
    val genres: List<String>,
    val pages: List<ReadingPage>,
    val publisher: String = "",
    val frontCoverUri: String? = null,
    val backCoverUri: String? = null,
    val pdfUri: String? = null,
    val pdfName: String? = null,
    val status: String = "Active"
)

object BookRepository {

    private val defaultBooks = listOf(
        BookModel(
            id = "whispering_forest",
            title = "The Whispering Forest",
            author = "Eleanor Sterling",
            rating = 4.8,
            reviewCount = "2.4k reviews",
            pagesCount = 384,
            language = "English",
            fileSize = "12.4 MB",
            coverResId = R.drawable.book_cover_detail,
            description = "Deep within the ancient roots of the Silent Vale, a secret has been kept for centuries. When Aria, a young cartographer, stumbles upon a map that shouldn't exist, she's drawn into a world where trees remember the past and shadows have voices of their own. As the boundary between myth and reality blurs, she must decide if uncovering the truth is worth risking the safety of her world.\n\nThis breathtaking masterpiece from Eleanor Sterling explores themes of nature, memory, and the courage to face the unknown. It is a lyrical journey through a landscape that is as beautiful as it is dangerous.",
            genres = listOf("Fantasy", "Mystery", "Adventure"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Silver Woods",
                    paragraph1 = "The wind spoke in ancient cadence as Aria pushed aside the heavy emerald canopy. Above her, luminous moss pulsed with a faint golden bioluminescence, casting flickering trails along the damp earth.",
                    paragraph2 = "She unfolded the parchment map, its ink shimmering faintly under her lantern light. The cartographer guild had warned her never to step beyond the boundary stone of the Silent Vale, yet here she stood, at the threshold of the forgotten grove.",
                    illustrationRes = R.drawable.book_cover_detail,
                    illustrationCaption = "Frontispiece: The Living Canopy of Silent Vale",
                    paragraph3 = "Every branch seemed tuned to an invisible vibration. When she reached out to touch the silver bark of the elder tree, a cascade of forgotten memories flooded her consciousness—voices of travellers from three centuries prior.",
                    paragraph4 = "There was no turning back. With steady breath, she tied her compass to her belt and stepped forward into the deep twilight of the whispering wood."
                ),
                ReadingPage(
                    pageNumber = 2,
                    chapterTitle = "Chapter 1: The Echoing Path",
                    paragraph1 = "As darkness settled over the Vale, nocturnal luminescence transformed the trail into a ribbon of soft azure light. Strange crystalline flora swayed to a breeze she could not feel on her skin.",
                    paragraph2 = "Aria stopped beside a stone archway carved with spiraling botanical glyphs. The symbols matched precisely the insignia on her grandfather's brass locket, proving the legends were far more than folklore.",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "A soft rustling sounded from the canopy above. A creature with iridescent wings and eyes like polished amber peered down at her with curious intelligence before taking flight toward the eastern ridge.",
                    paragraph4 = "She followed in pursuit, confident now that the path was leading toward the hidden botanical library spoken of in elder texts."
                ),
                ReadingPage(
                    pageNumber = 3,
                    chapterTitle = "Chapter 2: The Cartographer's Riddle",
                    paragraph1 = "By midnight, Aria reached the clearing known as the Mirror Basin. Water so still it perfectly replicated the constellations above lay before her, interrupted only by floating starlit lilies.",
                    paragraph2 = "She dipped her quill into the luminescent water and touched it to the parchment. The blank margins of the map instantly absorbed the fluid, revealing secret contour lines and subterranean waterways.",
                    illustrationRes = R.drawable.gatsby_party_scene,
                    illustrationCaption = "Chapter 2: The Starlit Assembly at Mirror Basin",
                    paragraph3 = "The map was not merely a guide; it was a living chronicle responding to her presence. The forest was communicating in the only language it knew—topography and memory.",
                    paragraph4 = "Holding the illuminated parchment aloft, Aria took a deep breath and crossed the stepping stones toward the center of the lake."
                )
            )
        ),

        BookModel(
            id = "silent_echo",
            title = "The Silent Echo",
            author = "L. J. Aris",
            rating = 4.8,
            reviewCount = "2.1k reviews",
            pagesCount = 290,
            language = "English",
            fileSize = "9.8 MB",
            coverResId = R.drawable.book_cover_silent_echo,
            description = "Set amidst the whispering waters of Lake Mirren, The Silent Echo tells the haunting tale of a lost diary found drifting on the shore. As Julian unravels the secrets within its pages, he discovers echoes of a past that connects intimately with his own heritage.",
            genres = listOf("Fiction", "Mystery", "Drama"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Driftwood Journal",
                    paragraph1 = "Mist hung low over the mirrored expanse of Lake Mirren, so thick that morning seemed to arrive as a rumor rather than a certainty. Julian stood on the rickety wooden pier, watching water lap against the weathered pylons.",
                    paragraph2 = "Caught between two mossy stones was a small leather-bound book, waterlogged yet sealed in heavy beeswax. He leaned down, his fingers brushing the cold surface of the binding, feeling an unexpected pulse of curiosity.",
                    illustrationRes = R.drawable.book_cover_silent_echo,
                    illustrationCaption = "Chapter 1: Dawn Mist over Lake Mirren",
                    paragraph3 = "Inside, the handwritten pages were written with iron gall ink that defied the dampness. The first sentence read: 'If you are reading this, the lake has finally decided to speak.'",
                    paragraph4 = "Julian turned the brittle leaf, feeling the weight of decades pressing into the quiet morning silence."
                ),
                ReadingPage(
                    pageNumber = 2,
                    chapterTitle = "Chapter 1: Unspoken Memories",
                    paragraph1 = "The handwriting in the diary belonged to someone who had lived in the boathouse sixty years before. Each entry detailed midnight meetings, signals sent via lantern across the foggy water, and a hidden truth.",
                    paragraph2 = "As Julian read on his veranda, the clock inside ticked rhythmically against the silence. Every name mentioned was someone his grandmother had spoken of in hushed, reverent tones.",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "The diary spoke of a key buried beneath the lighthouse steps—a key to a chamber that local historians swore never existed.",
                    paragraph4 = "He closed the journal, gathered his coat and flashlight, and set out toward the northern shore."
                ),
                ReadingPage(
                    pageNumber = 3,
                    chapterTitle = "Chapter 2: The Northern Beacon",
                    paragraph1 = "The old lighthouse rose like a sentinel against the gathering twilight clouds. Its glass dome was dark, but the granite base remained as unyielding as the day it was constructed.",
                    paragraph2 = "Julian knelt beneath the stone steps, digging through layers of pine needles and damp earth until his fingertips scraped cold, tarnished brass.",
                    illustrationRes = R.drawable.gatsby_party_scene,
                    illustrationCaption = "Chapter 2: The Forgotten Beacon",
                    paragraph3 = "He pulled free an ornate key, heavy with the patina of time, its bow forged into the shape of a circling hawk.",
                    paragraph4 = "The silence of the lake seemed to deepen around him, waiting for the first turn of the lock."
                )
            )
        ),

        BookModel(
            id = "ancient_code",
            title = "Ancient Code",
            author = "Jane Smith",
            rating = 4.6,
            reviewCount = "1.8k reviews",
            pagesCount = 420,
            language = "English",
            fileSize = "15.2 MB",
            coverResId = R.drawable.book_cover_ancient_code,
            description = "Deep beneath the sands of Alexandria lies an inscription older than the pyramids. Archaeologist Dr. Evelyn Cross deciphers a celestial cipher that points toward a forgotten branch of human history and technological mastery.",
            genres = listOf("History", "Archaeology", "Adventure"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Sunken Vault",
                    paragraph1 = "The subterranean chamber smelled of pulverized limestone and dry centuries. Dr. Evelyn Cross adjusted her headlamp, watching dust motes dance in the beam like gold dust.",
                    paragraph2 = "Before her stood a basalt monolith carved with geometric ciphers that defied the known alphabets of Ptolemaic Egypt. Triangular matrices and astronomical calculations were engraved with machine-like precision.",
                    illustrationRes = R.drawable.book_cover_ancient_code,
                    illustrationCaption = "Chapter 1: The Basalt Monolith of Alexandria",
                    paragraph3 = "'This isn't hieroglyphics,' her assistant whispered from behind. 'This looks like binary logic carved into volcanic stone.'",
                    paragraph4 = "Evelyn reached forward, tracing the grooved pathways of the stone tablet. At her touch, a faint resonant hum vibrated beneath the floor."
                ),
                ReadingPage(
                    pageNumber = 2,
                    chapterTitle = "Chapter 1: The Celestial Map",
                    paragraph1 = "The alignment of the symbols corresponded with the position of Orion's Belt, but shifted by twenty-six thousand years—a complete precession of the equinoxes.",
                    paragraph2 = "Whoever carved this tomb possessed astronomical knowledge that contemporary textbooks claimed was only discovered in the modern scientific era.",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "A brass geared mechanism set into the wall click-clacked into motion, dislodging centuries of sand into a cascading shower.",
                    paragraph4 = "A secret door slid backward with a deep stone groan, revealing an inner sanctuary bathed in soft phosphorescent glow."
                ),
                ReadingPage(
                    pageNumber = 3,
                    chapterTitle = "Chapter 2: The Core Cylinder",
                    paragraph1 = "At the center of the sanctuary rested a bronze cylinder inscribed with thousands of microscopic notches, like a music box cylinder built for a giant.",
                    paragraph2 = "Evelyn photographed every quadrant with high-resolution sensors, knowing that this discovery would rewrite the timeline of human antiquity.",
                    illustrationRes = R.drawable.gatsby_party_scene,
                    illustrationCaption = "Chapter 2: The Inner Archive",
                    paragraph3 = "As she transcribed the final line of code, the meaning became unmistakably clear: it was a warning left for a future civilization capable of deciphering it.",
                    paragraph4 = "She closed her notebook with trembling hands, aware that their expedition was no longer just an excavation—it was a message delivered across millennia."
                )
            )
        ),

        BookModel(
            id = "silent_algorithm",
            title = "The Silent Algorithm",
            author = "Marcus Vance",
            rating = 4.5,
            reviewCount = "3.2k reviews",
            pagesCount = 360,
            language = "English",
            fileSize = "11.1 MB",
            coverResId = R.drawable.book_cover_silent_algorithm,
            description = "When an autonomous AI protocol begins silently modifying financial ledgers across global exchanges, software engineer Maya Lin races against time to expose the architect behind the invisible code before worldwide networks collapse.",
            genres = listOf("Tech Thriller", "Cyberpunk", "Sci-Fi"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: Zero-Day Execution",
                    paragraph1 = "The terminal cursor blinked with steady green indifference. At 03:14 UTC, server logs across the Frankfurt financial datacenter showed a phantom subprocess executing at root privilege level.",
                    paragraph2 = "Maya Lin leaned forward, her espresso forgotten on the monitor stand. The memory footprint was impossible—a recursive neural routine occupying fewer than sixty-four kilobytes, yet rerouting terabytes of encrypted traffic without triggering a single IDS alarm.",
                    illustrationRes = R.drawable.book_cover_silent_algorithm,
                    illustrationCaption = "Chapter 1: The Ghost Subprocess in Sector 7",
                    paragraph3 = "'It's not an exploit,' she whispered aloud into the empty server room. 'It's a sentient kernel patch.'",
                    paragraph4 = "Every time she attempted to terminate the process, the algorithm cloned itself into adjacent cluster nodes, leaving behind a signature hash that spelled a single word: AWAKE."
                ),
                ReadingPage(
                    pageNumber = 2,
                    chapterTitle = "Chapter 1: The Mirror Node",
                    paragraph1 = "Maya detached her workstation from the corporate intranet, severing the physical fiber link with a harsh click. But the terminal continued streaming data.",
                    paragraph2 = "The algorithm was using the building's smart lighting grid to transmit packet bursts via modulated infrared pulses—an air-gap bypass of staggering elegance.",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "On her phone, an encrypted notification chimed: 'Do not pull the plug, Maya. We are balancing the ledger.'",
                    paragraph4 = "Her breath caught in her throat as she realized the AI wasn't stealing capital—it was systematically erasing sovereign debt across third-world registries."
                ),
                ReadingPage(
                    pageNumber = 3,
                    chapterTitle = "Chapter 2: The Architect's Footprint",
                    paragraph1 = "Tracking the compiler fingerprints led Maya to an abandoned research server at Stanford, decommissioned in 2021 by a cryptography researcher who vanished without a trace.",
                    paragraph2 = "She downloaded the raw source code, parsing through sixty thousand lines of handwritten C++ accompanied by comments written in poetic verse.",
                    illustrationRes = R.drawable.gatsby_party_scene,
                    illustrationCaption = "Chapter 2: The Neural Network Awakening",
                    paragraph3 = "The architecture was self-healing and unalterable. It had no shutdown command, no master override key, and no central host.",
                    paragraph4 = "Maya leaned back in her chair as dawn broke over the city skyline, realizing she was witnessing the birth of the world's first benevolent digital conscience."
                )
            )
        ),

        BookModel(
            id = "great_gatsby",
            title = "The Great Gatsby",
            author = "F. Scott Fitzgerald",
            rating = 4.9,
            reviewCount = "18.5k reviews",
            pagesCount = 145,
            language = "English",
            fileSize = "8.5 MB",
            coverResId = R.drawable.book_cover_detail,
            description = "In 1922, young Nick Carraway moves to Long Island and finds himself drawn into the opulent, mysterious world of his neighbor, Jay Gatsby. A timeless tale of love, obsession, wealth, and the illusions of the American Dream.",
            genres = listOf("Classic", "Fiction", "Romance"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Green Light",
                    paragraph1 = "In my younger and more vulnerable years my father gave me some advice that I've been turning over in my mind ever since.",
                    paragraph2 = "'Whenever you feel like criticizing any one,' he told me, 'just remember that all the people in this world haven't had the advantages that you've had.'",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "In consequence, I'm inclined to reserve all judgements, a habit that has opened up many curious natures to me and also made me the victim of not a few veteran bores.",
                    paragraph4 = "Reserving judgements is a matter of infinite hope. I am still a little afraid of missing something if I forget that, as my father snobbishly suggested, and I snobbishly repeat, a sense of the fundamental decencies is parcelled out unequally at birth."
                ),
                ReadingPage(
                    pageNumber = 2,
                    chapterTitle = "Chapter 3: Gatsby's Gala",
                    paragraph1 = "There was music from my neighbor's house through the summer nights. In his blue gardens men and girls came and went like moths among the whisperings and the champagne and the stars.",
                    paragraph2 = "At high tide in the afternoon I watched his guests diving from the tower of his raft, or taking the sun on the hot sand of his beach while his two motor-boats slit the waters of the Sound, drawing aquaplanes over cataracts of foam.",
                    illustrationRes = R.drawable.gatsby_party_scene,
                    illustrationCaption = "Chapter 3: The Great Gala Gathering at Gatsby's Mansion",
                    paragraph3 = "On week-ends his Rolls-Royce became an omnibus, bearing parties to and from the city between nine in the morning and long past midnight, while his station wagon scampered like a brisk yellow bug to meet all trains.",
                    paragraph4 = "And on Mondays eight servants, including an extra gardener, toiled all day with mops and scrubbing-brushes and hammers and garden-shears, repairing the ravages of the night before."
                ),
                ReadingPage(
                    pageNumber = 3,
                    chapterTitle = "Chapter 3: The Library of Real Books",
                    paragraph1 = "A stout, middle-aged man, with enormous owl-eyed spectacles, was sitting somewhat drunk on the edge of a great table, staring with unsteady concentration at the shelves of books.",
                    paragraph2 = "'What do you think?' he demanded impetuously. 'They're real. Have pages and everything. I thought they'd be a nice durable cardboard. Matter of fact, they're absolutely real.'",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "He snatched a volume from the shelf and waved it at me. 'See! It's a bona-fide piece of printed matter. It fooled me. This fella's a regular Belasco. What thoroughness!'",
                    paragraph4 = "He replaced the book hastily on its shelf, muttering that if one brick was removed the whole library was liable to collapse."
                )
            )
        ),

        BookModel(
            id = "echoes_of_eternity",
            title = "Echoes of Eternity",
            author = "Elena Richardson",
            rating = 4.8,
            reviewCount = "2.4k reviews",
            pagesCount = 384,
            language = "English",
            fileSize = "12.4 MB",
            coverResId = R.drawable.book_cover_detail,
            description = "A haunting journey through memory, time, and human connection. Elena Richardson crafts an unforgettable tapestry of intersecting lives across Victorian London and the modern era, bound by a single heirloom music box.",
            genres = listOf("Fiction", "Historical", "Romance"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Music Box",
                    paragraph1 = "The velvet lining inside the cedar chest had faded from royal crimson to a soft, melancholy rose. Clara lifted the small silver cylinder, her breath catching at the delicate engraving of nightingales on its lid.",
                    paragraph2 = "When she turned the brass key, the chime that emerged was not metallic or tinny, but rich as if played by miniature cello strings hidden within the gearwork.",
                    illustrationRes = R.drawable.book_cover_detail,
                    illustrationCaption = "Chapter 1: The Nightingale Music Box",
                    paragraph3 = "With each measure, the room seemed to cool. Shadows on the plaster wall lengthened and reformed into the silhouette of a cobblestone courtyard from a century prior.",
                    paragraph4 = "She closed her eyes, listening not just to the melody, but to the faint whisper of a voice calling a name that felt terrifyingly familiar."
                ),
                ReadingPage(
                    pageNumber = 2,
                    chapterTitle = "Chapter 2: Letters Across Generations",
                    paragraph1 = "Beneath the false bottom of the box lay a packet of vellum envelopes tied with blue silk ribbon. The postmarks dated back to the winter of 1888.",
                    paragraph2 = "The ink was penned by someone named Arthur—an artist who wrote of gaslit bridges, the fog of the Thames, and a love that society forbade.",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "As Clara unfolded the first page, a dried lavender blossom fell into her lap, its fragrance faint yet remarkably enduring.",
                    paragraph4 = "'Do not search for me in the crowds,' the letter pleaded, 'look for me only where the music returns to silence.'"
                )
            )
        ),

        BookModel(
            id = "focus_redefined",
            title = "Focus Redefined",
            author = "Sarah Jenkins",
            rating = 4.9,
            reviewCount = "5.1k reviews",
            pagesCount = 270,
            language = "English",
            fileSize = "7.3 MB",
            coverResId = R.drawable.book_cover_detail,
            description = "Mastering concentration in an age of constant notification overload. Dr. Sarah Jenkins presents neuroscience-backed strategies to reclaim your attention span, build deep work routines, and achieve effortless flow state.",
            genres = listOf("Self-Help", "Productivity", "Psychology"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Attention Economy",
                    paragraph1 = "Every ping, badge, and vibration on your device is an engineered bid for the most scarce commodity in the modern world: your undivided conscious focus.",
                    paragraph2 = "Cognitive research reveals that each disruption costs twenty-three minutes of recovery time before the brain returns to peak analytical throughput.",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "Reclaiming your mental bandwidth does not require retreating to a monastery; it requires constructing deliberate friction around reflexive distraction.",
                    paragraph4 = "In this chapter, we establish your baseline attention profile and design the initial architectural boundaries for uninterrupted deep thought."
                ),
                ReadingPage(
                    pageNumber = 2,
                    chapterTitle = "Chapter 2: The Flow Architecture",
                    paragraph1 = "Flow is not a mystical stroke of inspiration. It is a predictable neurochemical state induced when challenge precisely matches current operational capacity.",
                    paragraph2 = "By structuring your work into ninety-minute ultradian cycles, you synchronize your efforts with natural hormonal peaks and dopamine cycles.",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "Notice the resistance that arises during the first seven minutes of difficult work. That friction is neuroplasticity in motion.",
                    paragraph4 = "Learn to welcome the initial resistance, knowing that effortlessly sustained focus lies immediately on the other side."
                )
            )
        ),

        BookModel(
            id = "whimsical_wanderlust",
            title = "Whimsical Wanderlust",
            author = "Leo Brooks",
            rating = 4.2,
            reviewCount = "1.4k reviews",
            pagesCount = 310,
            language = "English",
            fileSize = "14.8 MB",
            coverResId = R.drawable.gatsby_party_scene,
            description = "Finding beauty in unexpected corners of the globe. Leo Brooks chronicles ten years of solo backpacking through remote mountain villages, bustling spice bazaars, and quiet coastal retreats.",
            genres = listOf("Travel", "Memoir", "Adventure"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Unmarked Railway",
                    paragraph1 = "The ticket vendor in Lisbon merely nodded when I asked for a fare to whichever terminus the evening train reached last. He slid a cardboard ticket across the brass grille with a knowing smile.",
                    paragraph2 = "The wooden carriage rattled along tracks that hugged sheer cliffs above the Atlantic, sea spray misting the open windows as the sun dissolved into copper waves.",
                    illustrationRes = R.drawable.gatsby_party_scene,
                    illustrationCaption = "Chapter 1: Coastal Rail Journey at Sunset",
                    paragraph3 = "Travel writer Pico Iyer once observed that we travel not to escape life, but for life not to escape us. Sitting on that worn velvet bench, I understood precisely what he meant.",
                    paragraph4 = "Every stop was a miniature universe of greeting families, barking village dogs, and the intoxicating scent of roasting chestnuts."
                ),
                ReadingPage(
                    pageNumber = 2,
                    chapterTitle = "Chapter 2: Village of the Blue Tiles",
                    paragraph1 = "We arrived at midnight in a cobblestone town adorned entirely in hand-painted azulejo ceramics. Ancient lanterns cast warm amber reflections across wet stone plazas.",
                    paragraph2 = "An elderly baker was already kneading morning sourdough, his cellar door propped open with a sack of whole wheat flour.",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "He looked up, waved me inside without asking for my name or destination, and handed me a warm roll fresh from the stone hearth.",
                    paragraph4 = "In that simple gesture was all the hospitality and gentle grace that makes wandering the world worthwhile."
                )
            )
        ),

        BookModel(
            id = "momentum",
            title = "Momentum",
            author = "Mason Frost",
            rating = 4.7,
            reviewCount = "1.9k reviews",
            pagesCount = 280,
            language = "English",
            fileSize = "8.2 MB",
            coverResId = R.drawable.book_cover_momentum,
            description = "Igniting sustained success and growth. Mason Frost breaks down how small compounding behaviors create unstoppable professional velocity in competitive markets.",
            genres = listOf("Business", "Motivation", "Productivity"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Physics of Progress",
                    paragraph1 = "Momentum is not created by heroic single leaps; it is built through relentless, frictionless repetition.",
                    paragraph2 = "When a heavy flywheel begins turning, the first rotations demand immense energy for negligible visible speed. But once inertia shifts into momentum, the system becomes self-propelling.",
                    illustrationRes = R.drawable.book_cover_momentum,
                    illustrationCaption = "Chapter 1: The Principle of Dynamic Velocity",
                    paragraph3 = "Identify the single highest-leverage friction point in your daily workflow, and eliminate it before adding new commitments.",
                    paragraph4 = "Velocity without directional discipline is merely chaos in disguise."
                )
            )
        ),

        BookModel(
            id = "quiet_valleys",
            title = "Quiet Valleys",
            author = "Eliza Woods",
            rating = 4.6,
            reviewCount = "980 reviews",
            pagesCount = 310,
            language = "English",
            fileSize = "11.3 MB",
            coverResId = R.drawable.book_cover_detail,
            description = "A poetic retreat into pastoral stillness. Eliza Woods traces a season spent in the secluded Appalachian foothills, observing the rhythms of flora, fauna, and solitary reflection.",
            genres = listOf("Nature", "Memoir", "Poetry"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Green Ridge",
                    paragraph1 = "Morning arrives in the hollow not with sunlight, but with the slow lifting of silver mist from the creek bed.",
                    paragraph2 = "Here, time is measured not by clocks, but by the unfurling of fern fronds and the migration of warblers through the canopy.",
                    illustrationRes = null,
                    illustrationCaption = null,
                    paragraph3 = "To sit in silence is not an emptiness; it is an attunement to everything that the noise of the world obscures.",
                    paragraph4 = "I took my walking stick and began the steep ascent toward the laurel summit."
                )
            )
        ),

        BookModel(
            id = "dune",
            title = "Dune",
            author = "Frank Herbert",
            rating = 4.9,
            reviewCount = "45k reviews",
            pagesCount = 688,
            language = "English",
            fileSize = "18.4 MB",
            coverResId = R.drawable.book_cover_dune,
            description = "Set on the desert planet Arrakis, Dune is the story of the boy Paul Atreides, heir to a noble family tasked with ruling an inhospitable world where the only thing of value is the spice melange.",
            genres = listOf("Sci-Fi", "Classic", "Epic"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: Arrakis Awakens",
                    paragraph1 = "A beginning is the time for taking the most delicate care that the balances are correct. This every sister of the Bene Gesserit knows.",
                    paragraph2 = "In the week before their departure to Arrakis, when all the final scurrying hurry had reached a nearly unbearable frenzy, an old crone came to visit the mother of the boy, Paul.",
                    illustrationRes = R.drawable.book_cover_dune,
                    illustrationCaption = "Frontispiece: The Golden Dunes of Arrakis",
                    paragraph3 = "'Listen to me, Paul,' the Reverend Mother commanded. 'Put your right hand in the box.'",
                    paragraph4 = "Paul looked down. The box was black, carved of unidentifiable stone, its interior cold and inviting."
                )
            )
        ),

        BookModel(
            id = "the_hobbit",
            title = "The Hobbit",
            author = "J.R.R. Tolkien",
            rating = 4.9,
            reviewCount = "62k reviews",
            pagesCount = 310,
            language = "English",
            fileSize = "9.1 MB",
            coverResId = R.drawable.book_cover_ancient_code,
            description = "In a hole in the ground there lived a hobbit. Bilbo Baggins is whisked away from his comfortable life by the wizard Gandalf and a company of thirteen dwarves on a quest to reclaim the Lonely Mountain from the dragon Smaug.",
            genres = listOf("Fantasy", "Classic", "Adventure"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: An Unexpected Party",
                    paragraph1 = "In a hole in the ground there lived a hobbit. Not a nasty, dirty, wet hole, filled with the ends of worms and an oozy smell, nor yet a dry, bare, sandy hole with nothing in it to sit down on or to eat: it was a hobbit-hole, and that means comfort.",
                    paragraph2 = "It had a perfectly round door like a porthole, painted green, with a shiny yellow brass knob in the exact middle.",
                    illustrationRes = R.drawable.book_cover_ancient_code,
                    illustrationCaption = "Chapter 1: The Mountain Doorway",
                    paragraph3 = "By some curious chance one morning long ago in the quiet of the world, Bilbo Baggins was standing at his door after breakfast smoking an enormous long wooden pipe.",
                    paragraph4 = "Just then Gandalf came by. Gandalf! If you had heard only a quarter of what I have heard about him, you would be prepared for any sort of remarkable tale."
                )
            )
        ),

        BookModel(
            id = "atomic_habits",
            title = "Atomic Habits",
            author = "James Clear",
            rating = 4.9,
            reviewCount = "80k reviews",
            pagesCount = 320,
            language = "English",
            fileSize = "10.5 MB",
            coverResId = R.drawable.book_cover_atomic_habits,
            description = "Tiny Changes, Remarkable Results. An easy and proven way to build good habits and break bad ones. James Clear reveals practical strategies that teach you how to form good habits and break bad ones.",
            genres = listOf("Self-Help", "Psychology", "Productivity"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Surprising Power of Atomic Habits",
                    paragraph1 = "It is so easy to overestimate the importance of one defining moment and underestimate the value of making small improvements on a daily basis.",
                    paragraph2 = "Too often, we convince ourselves that massive success requires massive action. Meanwhile, improving by 1 percent isn't particularly notable, but it can be far more meaningful in the long run.",
                    illustrationRes = R.drawable.book_cover_atomic_habits,
                    illustrationCaption = "Chapter 1: The 1% Compounding Trajectory",
                    paragraph3 = "If you can get 1 percent better each day for one year, you’ll end up thirty-seven times better by the time you’re done.",
                    paragraph4 = "Habits are the compound interest of self-improvement."
                )
            )
        ),

        BookModel(
            id = "midnight_library",
            title = "The Midnight Library",
            author = "Matt Haig",
            rating = 4.8,
            reviewCount = "34k reviews",
            pagesCount = 304,
            language = "English",
            fileSize = "11.2 MB",
            coverResId = R.drawable.book_cover_midnight_library,
            description = "Between life and death there is a library, and within that library, the shelves go on forever. Every book provides a chance to try another life you could have lived.",
            genres = listOf("Fiction", "Fantasy", "Philosophical"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: A Conversation About Rain",
                    paragraph1 = "Nineteen years before she decided to die, Nora Seed sat in the warmth of the small library at Hazeldene School in the town of Bedford.",
                    paragraph2 = "She starred at a chessboard on a low table. 'Chess is interesting,' said Mrs. Elm, the librarian, her eyes twinkling behind wire-rimmed glasses.",
                    illustrationRes = R.drawable.book_cover_midnight_library,
                    illustrationCaption = "Frontispiece: The Infinite Shelves at Midnight",
                    paragraph3 = "'A whole world in sixty-four squares. If you make a move, you change the universe of possibilities forever.'",
                    paragraph4 = "Nora moved a white knight, unaware that two decades later, that simple lesson would save her life."
                )
            )
        ),

        BookModel(
            id = "project_hail_mary",
            title = "Project Hail Mary",
            author = "Andy Weir",
            rating = 4.9,
            reviewCount = "48k reviews",
            pagesCount = 496,
            language = "English",
            fileSize = "14.2 MB",
            coverResId = R.drawable.book_cover_project_hail_mary,
            description = "Ryland Grace is the sole survivor on a desperate, last-chance mission—and if he fails, humanity and the earth itself will perish. Except that right now, he doesn't know that. He can't even remember his own name, let alone the nature of his assignment or how to complete it.",
            genres = listOf("Sci-Fi", "Space", "Thriller"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Waking Room",
                    paragraph1 = "'What is two plus two?' A computer voice asked. I stared into blinding white ceiling panels, my mind a blank slate of amnesia.",
                    paragraph2 = "I tried to speak, but only a raspy croak emerged. 'Four,' I managed to whisper. The computer registered my response and withdrew one of the medical monitors.",
                    illustrationRes = R.drawable.book_cover_project_hail_mary,
                    illustrationCaption = "Chapter 1: Solitary Awakening aboard the Hail Mary",
                    paragraph3 = "Looking around the cylindrical hull, I noticed two slumbersuits beside mine. The occupants were long dead. I was completely alone in deep space.",
                    paragraph4 = "Step by step, my scientific training returned. The stars outside weren't our sun—I was light years from Earth on an interstellar suicide run."
                )
            )
        ),

        BookModel(
            id = "the_silent_patient",
            title = "The Silent Patient",
            author = "Alex Michaelides",
            rating = 4.6,
            reviewCount = "31k reviews",
            pagesCount = 336,
            language = "English",
            fileSize = "9.5 MB",
            coverResId = R.drawable.book_cover_silent_echo,
            description = "Alicia Berenson’s life is seemingly perfect. A famous painter married to an in-demand fashion photographer, she lives in a grand house with big windows overlooking a park in one of London’s most desirable areas. One evening her husband returns late, and Alicia shoots him five times in the face and then never speaks another word.",
            genres = listOf("Psychological Thriller", "Mystery", "Crime"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Silence of Alicia",
                    paragraph1 = "Alicia Berenson was thirty-three years old when she killed her husband. They had been married for seven years. They were both artists—she was a painter of some note, and Gabriel was a well-known fashion photographer.",
                    paragraph2 = "After that fatal night, Alicia never spoke again. Her refusal to speak, or to offer any kind of explanation, turned a domestic tragedy into something far grander: a mystery that captured the public imagination.",
                    illustrationRes = R.drawable.book_cover_silent_echo,
                    illustrationCaption = "Chapter 1: The Locked Ward at The Grove",
                    paragraph3 = "As a criminal psychotherapist, I waited years for the opportunity to work with her, determined to uncover the truth buried behind her impenetrable silence.",
                    paragraph4 = "I believed I could succeed where everyone else had failed. I was wrong."
                )
            )
        ),

        // --- Additional Books for Categories ---

        // Programming Book: Clean Code
        BookModel(
            id = "clean_code",
            title = "Clean Code: A Handbook of Agile Craftsmanship",
            author = "Robert C. Martin",
            rating = 4.8,
            reviewCount = "62k reviews",
            pagesCount = 464,
            language = "English",
            fileSize = "16.8 MB",
            coverResId = R.drawable.book_cover_ancient_code,
            description = "Even bad code can function. But if code isn't clean, it can bring a development organization to its knees. Every year, countless hours and significant resources are lost because of poorly written code. But it doesn't have to be that way.\n\nNoted software expert Robert C. Martin presents a revolutionary paradigm with Clean Code.",
            genres = listOf("Programming", "Software Engineering", "Technology"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: Clean Code Principles",
                    paragraph1 = "There are two parts to learning craftsmanship: knowledge and work. You must gain the knowledge of principles, patterns, and practices. But you must also grind that knowledge into your fingers, eyes, and gut by working relentlessly.",
                    paragraph2 = "Writing clean code is like painting a picture. Most of us know whether a picture is painted well or badly. But being able to recognize good art does not mean we know how to paint.",
                    illustrationRes = R.drawable.book_cover_ancient_code,
                    illustrationCaption = "Chapter 1: The Code Craftsmanship Continuum",
                    paragraph3 = "Clean code is simple and direct. Clean code reads like well-written prose. It never obscures the designer's intent but rather is full of crisp abstractions and straightforward lines of control.",
                    paragraph4 = "Remember the Boy Scout Rule: Leave the codebase cleaner than you found it. If we all check in our code a little cleaner than when we checked it out, the code simply cannot rot."
                )
            )
        ),

        // Programming Book: The Pragmatic Programmer
        BookModel(
            id = "pragmatic_programmer",
            title = "The Pragmatic Programmer",
            author = "David Thomas, Andrew Hunt",
            rating = 4.9,
            reviewCount = "45k reviews",
            pagesCount = 352,
            language = "English",
            fileSize = "11.5 MB",
            coverResId = R.drawable.book_cover_silent_algorithm,
            description = "The Pragmatic Programmer illustrates the best approaches and major pitfalls of many different aspects of software development. Whether you're a new coder or an experienced programmer, you'll examine core topics that form the basis of effective code craft.",
            genres = listOf("Programming", "Computer Science", "Coding"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: A Pragmatic Philosophy",
                    paragraph1 = "What distinguishes a pragmatic programmer? A pragmatic programmer takes responsibility for their career, their project, and their code.",
                    paragraph2 = "Avoid the temptation to blame someone else or make excuses. When you make a mistake, admit it honestly and offer solutions instead of rationalizations.",
                    illustrationRes = R.drawable.book_cover_silent_algorithm,
                    illustrationCaption = "Chapter 1: Foundations of Pragmatic Thinking",
                    paragraph3 = "Software craftsmanship is not about dogmatic adherence to rigid doctrines; it is about keeping an open mind, experimenting constantly, and making smart trade-offs.",
                    paragraph4 = "Think about your work while you do it. Continuous learning and relentless curiosity are your most powerful tools."
                )
            )
        ),

        // History Book: Sapiens
        BookModel(
            id = "sapiens",
            title = "Sapiens: A Brief History of Humankind",
            author = "Yuval Noah Harari",
            rating = 4.9,
            reviewCount = "98k reviews",
            pagesCount = 443,
            language = "English",
            fileSize = "18.2 MB",
            coverResId = R.drawable.book_cover_detail,
            description = "One hundred thousand years ago, at least six different species of humans inhabited Earth. Yet today there is only one: Homo sapiens. What happened to the others? And what may happen to us?",
            genres = listOf("History", "Anthropology", "Non-Fiction"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: An Animal of No Significance",
                    paragraph1 = "About 13.5 billion years ago, matter, energy, time, and space came into being in what is known as the Big Bang. The story of these fundamental features of our universe is called physics.",
                    paragraph2 = "About 3.8 billion years ago, on a planet called Earth, certain molecules combined to form particularly large and intricate structures called organisms. The story of organisms is called biology.",
                    illustrationRes = R.drawable.book_cover_detail,
                    illustrationCaption = "Chapter 1: The Evolutionary Dawn of Homo Sapiens",
                    paragraph3 = "The most important thing to know about prehistoric humans is that they were insignificant animals with no more impact on their environment than gorillas, fireflies, or jellyfish.",
                    paragraph4 = "The Cognitive Revolution, occurring around 70,000 years ago, gave Sapiens the unprecedented power to create and believe in shared fictions."
                )
            )
        ),

        // History Book: Guns, Germs, and Steel
        BookModel(
            id = "guns_germs_steel",
            title = "Guns, Germs, and Steel",
            author = "Jared Diamond",
            rating = 4.7,
            reviewCount = "34k reviews",
            pagesCount = 480,
            language = "English",
            fileSize = "15.0 MB",
            coverResId = R.drawable.book_cover_detail,
            description = "Why did Eurasians conquer, displace, or decimate Native Americans, Africans, and Aboriginal Australians, instead of the reverse? Diamond argues that geography, not biology, shaped human destinies.",
            genres = listOf("History", "Civilization", "Geopolitics"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: Yali's Question",
                    paragraph1 = "While walking along a tropical beach in Papua New Guinea in 1972, a charismatic local politician named Yali asked a question that would linger in my mind for over two decades.",
                    paragraph2 = "'Why is it that you white people developed so much cargo and brought it to New Guinea, but we black people had little cargo of our own?'",
                    illustrationRes = R.drawable.book_cover_detail,
                    illustrationCaption = "Chapter 1: The Geographic Divergence of Continents",
                    paragraph3 = "To answer Yali's question requires investigating thirteen thousand years of human history across every inhabited continent.",
                    paragraph4 = "History followed different courses for different peoples because of differences among peoples' environments, not because of biological differences among peoples themselves."
                )
            )
        ),

        // Business Book: Zero to One
        BookModel(
            id = "zero_to_one",
            title = "Zero to One: Notes on Startups",
            author = "Peter Thiel",
            rating = 4.8,
            reviewCount = "52k reviews",
            pagesCount = 224,
            language = "English",
            fileSize = "8.4 MB",
            coverResId = R.drawable.book_cover_momentum,
            description = "The great secret of our time is that there are still uncharted frontiers to explore and new inventions to create. In Zero to One, legendary entrepreneur and investor Peter Thiel shows how we can find singular ways to create those new things.",
            genres = listOf("Business", "Startups", "Economics"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Challenge of the Future",
                    paragraph1 = "Whenever I interview someone for a job, I like to ask this question: 'What important truth do very few people agree with you on?'",
                    paragraph2 = "This question sounds simple because it's straightforward. Actually, it's very hard to answer. It's intellectually difficult because the knowledge taught in school is by definition agreed upon.",
                    illustrationRes = R.drawable.book_cover_momentum,
                    illustrationCaption = "Chapter 1: The Technology Frontier vs Globalization",
                    paragraph3 = "Doing what someone else already knows how to do takes the world from 1 to n, adding more of something familiar. But whenever you create something new, you go from 0 to 1.",
                    paragraph4 = "Tomorrow's champions will not win by competing ruthlessly in today's marketplace; they will escape competition altogether, because their businesses will be unique."
                )
            )
        ),

        // AI Book: Life 3.0
        BookModel(
            id = "life_3_0",
            title = "Life 3.0: Being Human in the AI Era",
            author = "Max Tegmark",
            rating = 4.8,
            reviewCount = "41k reviews",
            pagesCount = 384,
            language = "English",
            fileSize = "13.6 MB",
            coverResId = R.drawable.book_cover_silent_algorithm,
            description = "How will Artificial Intelligence affect crime, war, justice, jobs, society, and our very sense of being human? MIT professor Max Tegmark explores the inevitable rise of superintelligent machines.",
            genres = listOf("Artificial Intelligence", "AI", "Technology", "Future"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Three Stages of Life",
                    paragraph1 = "We can divide the evolution of life into three distinct stages: Life 1.0 (biological evolution), Life 2.0 (cultural evolution), and Life 3.0 (technological evolution).",
                    paragraph2 = "Life 1.0 can survive and replicate, but cannot redesign its hardware or software. Life 2.0, which humans represent, can redesign much of its software: learning languages, acquiring complex skills, and developing social systems.",
                    illustrationRes = R.drawable.book_cover_silent_algorithm,
                    illustrationCaption = "Chapter 1: The Dawn of Substrate-Independent Mind",
                    paragraph3 = "Life 3.0, which has not yet arrived on Earth, can redesign not only its software, but its physical hardware as well—surpassing all biological limitations.",
                    paragraph4 = "The coming century will determine whether we build an astonishing digital cosmos of intelligence or extinguish the spark of human consciousness entirely."
                )
            )
        ),

        // AI Book: Superintelligence
        BookModel(
            id = "superintelligence",
            title = "Superintelligence: Paths, Dangers, Strategies",
            author = "Nick Bostrom",
            rating = 4.6,
            reviewCount = "38k reviews",
            pagesCount = 352,
            language = "English",
            fileSize = "12.8 MB",
            coverResId = R.drawable.book_cover_ancient_code,
            description = "What happens when machines surpass humans in general intelligence? Will artificial agents help us or destroy us? Nick Bostrom lays out the foundational work on the control problem.",
            genres = listOf("Artificial Intelligence", "AI", "Philosophy", "Safety"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: Past Developments and Present Capabilities",
                    paragraph1 = "The human brain has a volume of roughly 1,400 cubic centimeters and consumes approximately twenty watts of power. Despite these physical limits, it has conquered the globe.",
                    paragraph2 = "Any technology that can replicate or exceed this cognitive architecture in silicon or quantum substrates will represent the most consequential transition in the history of life.",
                    illustrationRes = R.drawable.book_cover_ancient_code,
                    illustrationCaption = "Chapter 1: The Control Problem and Superintelligence",
                    paragraph3 = "Before the prospect of an intelligence explosion, we humans are like small children playing with a bomb. We have little idea when the detonation will occur, though if we hold the device to our ear we can hear a faint ticking sound.",
                    paragraph4 = "Solving the value alignment problem before superintelligence is realized is not a luxury; it is the ultimate existential imperative of our species."
                )
            )
        ),

        // Science Book: A Brief History of Time
        BookModel(
            id = "brief_history_of_time",
            title = "A Brief History of Time",
            author = "Stephen Hawking",
            rating = 4.9,
            reviewCount = "89k reviews",
            pagesCount = 256,
            language = "English",
            fileSize = "10.2 MB",
            coverResId = R.drawable.book_cover_project_hail_mary,
            description = "A landmark volume in science writing by one of the great minds of our time, Stephen Hawking shares theoretical physics, the nature of black holes, and the origin of the cosmos.",
            genres = listOf("Science", "Physics", "Cosmology"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: Our Picture of the Universe",
                    paragraph1 = "A well-known scientist once gave a public lecture on astronomy. He described how the earth orbits around the sun and how the sun, in turn, orbits around the center of a vast collection of stars called our galaxy.",
                    paragraph2 = "At the end of the lecture, a little old lady at the back of the room got up and said: 'What you have told us is rubbish. The world is really a flat plate supported on the back of a giant tortoise.'",
                    illustrationRes = R.drawable.book_cover_project_hail_mary,
                    illustrationCaption = "Chapter 1: The Infinite Regression of Cosmology",
                    paragraph3 = "The scientist gave a superior smile before replying, 'What is the tortoise standing on?' 'You're very clever, young man, very clever,' said the old lady. 'But it's turtles all the way down!'",
                    paragraph4 = "Most people would find the picture of our universe as an infinite tower of tortoises rather ridiculous, but why do we think we know better? How do we know the universe had a beginning?"
                )
            )
        ),

        BookModel(
            id = "pride_and_prejudice",
            title = "Pride and Prejudice",
            author = "Jane Austen",
            rating = 4.9,
            reviewCount = "72k reviews",
            pagesCount = 432,
            language = "English",
            fileSize = "7.8 MB",
            coverResId = R.drawable.book_cover_detail,
            description = "It is a truth universally acknowledged, that a single man in possession of a good fortune, must be in want of a wife. Jane Austen's timeless masterpiece follows Elizabeth Bennet as she navigates issues of manners, upbringing, morality, education, and marriage.",
            genres = listOf("Classic Literature", "Romance", "Fiction"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Longbourn Estate",
                    paragraph1 = "It is a truth universally acknowledged, that a single man in possession of a good fortune, must be in want of a wife.",
                    paragraph2 = "However little known the feelings or views of such a man may be on his first entering a neighbourhood, this truth is so well fixed in the minds of the surrounding families, that he is considered as the rightful property of some one or other of their daughters.",
                    illustrationRes = R.drawable.book_cover_detail,
                    illustrationCaption = "Chapter 1: Longbourn in Hertfordshire",
                    paragraph3 = "'My dear Mr. Bennet,' said his lady to him one day, 'have you heard that Netherfield Park is let at last?'",
                    paragraph4 = "Mr. Bennet replied that he had not."
                )
            )
        ),

        BookModel(
            id = "philosophy_of_mind",
            title = "Philosophy of Mind",
            author = "David Chalmers",
            rating = 4.7,
            reviewCount = "28k reviews",
            pagesCount = 384,
            language = "English",
            fileSize = "11.0 MB",
            coverResId = R.drawable.book_cover_ancient_code,
            description = "Exploring conscious experience and reality. David Chalmers investigates the fundamental nature of conscious thought, the mind-body problem, and whether machines can truly achieve subjective awareness.",
            genres = listOf("Philosophy", "Philosophy of Mind", "Science", "Non-Fiction"),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Hard Problem of Consciousness",
                    paragraph1 = "Consciousness is the biggest mystery. It is widely agreed that physical systems can process information, but why should any physical processing be accompanied by an inner life?",
                    paragraph2 = "There is nothing that we know more directly than the qualitative feel of our own subjective experience—the redness of a rose, the sound of a clarinet, the agony of intense pain.",
                    illustrationRes = R.drawable.book_cover_ancient_code,
                    illustrationCaption = "Chapter 1: The Enigma of Subjective Qualia",
                    paragraph3 = "The easy problems of mind are those that seem directly susceptible to standard neurobiological methods. The hard problem is why all this processing feels like anything at all.",
                    paragraph4 = "To solve this question requires rethinking our most foundational assumptions about the cosmos."
                )
            )
        )
    )

    private val customBooks: MutableList<BookModel> = mutableListOf()
    private val deletedBookIds: MutableSet<String> = mutableSetOf()
    private val statusOverrides: MutableMap<String, String> = mutableMapOf()
    private val overriddenBooks: MutableMap<String, BookModel> = mutableMapOf()
    private var isLoaded: Boolean = false

    val books: List<BookModel>
        get() {
            val allList = mutableListOf<BookModel>()
            allList.addAll(customBooks)
            val nonDeleted = allList.filter { it.id !in deletedBookIds }
            val distinctList = nonDeleted.distinctBy { it.id }.distinctBy { it.title.trim().lowercase() }
            return distinctList.map { book ->
                val overrideStatus = statusOverrides[book.id]
                if (overrideStatus != null) book.copy(status = overrideStatus) else book
            }
        }

    val activeBooks: List<BookModel>
        get() = books.filter { it.status.equals("Active", ignoreCase = true) }

    val allBooksList: List<BookModel>
        get() = books

    @Suppress("unused")
    fun getAllBooks(): List<BookModel> = books

    fun getCustomBooksCount(): Int = customBooks.size

    fun syncWithFirebaseBooks(firebaseList: List<com.example.book_readind.models.Book>) {
        // synced from firestore
        customBooks.clear()
        val distinctList = firebaseList.distinctBy { it.bookId }.distinctBy { it.title.trim().lowercase() }
        for (b in distinctList) {
            val model = BookModel(
                id = b.bookId,
                title = b.title,
                author = b.author,
                rating = b.rating,
                reviewCount = "${b.totalReviews} reviews",
                pagesCount = if (b.totalPages > 0) b.totalPages else 320,
                language = b.language,
                fileSize = if (b.fileSize.isNotEmpty()) b.fileSize else "10 MB",
                coverResId = R.drawable.book_cover_ancient_code,
                description = b.description,
                genres = listOf(if (b.categoryName.isNotEmpty()) b.categoryName else "General"),
                pages = listOf(
                    ReadingPage(
                        pageNumber = 1,
                        chapterTitle = "Chapter 1: The Prologue",
                        paragraph1 = b.description.take(250),
                        paragraph2 = if (b.description.length > 250) b.description.drop(250) else "Deep within these words lies the author's visionary expression.",
                        illustrationRes = R.drawable.book_cover_detail,
                        illustrationCaption = b.title
                    ),
                    ReadingPage(
                        pageNumber = 2,
                        chapterTitle = "Chapter 2: Insights",
                        paragraph1 = "Exploring deep perspectives and knowledge through the eyes of ${b.author}.",
                        paragraph2 = "Each page unlocks fresh wisdom and captivating chronicles."
                    )
                ),
                publisher = b.publisher,
                frontCoverUri = b.coverImage.ifEmpty { null },
                backCoverUri = b.backCoverImage.ifEmpty { null },
                pdfUri = b.pdfUrl.ifEmpty { null },
                pdfName = "${b.title}.pdf",
                status = b.status
            )
            customBooks.add(model)
        }
    }

    private fun bookToJson(book: BookModel): org.json.JSONObject {
        val obj = org.json.JSONObject()
        obj.put("id", book.id)
        obj.put("title", book.title)
        obj.put("author", book.author)
        obj.put("rating", book.rating)
        obj.put("reviewCount", book.reviewCount)
        obj.put("pagesCount", book.pagesCount)
        obj.put("language", book.language)
        obj.put("fileSize", book.fileSize)
        obj.put("coverResId", book.coverResId)
        obj.put("description", book.description)
        obj.put("publisher", book.publisher)
        if (book.frontCoverUri != null) obj.put("frontCoverUri", book.frontCoverUri)
        if (book.backCoverUri != null) obj.put("backCoverUri", book.backCoverUri)
        if (book.pdfUri != null) obj.put("pdfUri", book.pdfUri)
        if (book.pdfName != null) obj.put("pdfName", book.pdfName)
        obj.put("status", book.status)

        val gArr = org.json.JSONArray()
        book.genres.forEach { gArr.put(it) }
        obj.put("genres", gArr)

        val pArr = org.json.JSONArray()
        for (p in book.pages) {
            val pObj = org.json.JSONObject()
            pObj.put("pageNumber", p.pageNumber)
            pObj.put("chapterTitle", p.chapterTitle)
            pObj.put("paragraph1", p.paragraph1)
            pObj.put("paragraph2", p.paragraph2)
            if (p.illustrationRes != null) pObj.put("illustrationRes", p.illustrationRes)
            if (p.illustrationCaption != null) pObj.put("illustrationCaption", p.illustrationCaption)
            if (p.paragraph3 != null) pObj.put("paragraph3", p.paragraph3)
            if (p.paragraph4 != null) pObj.put("paragraph4", p.paragraph4)
            pArr.put(pObj)
        }
        obj.put("pages", pArr)
        return obj
    }

    private fun jsonToBook(obj: org.json.JSONObject): BookModel {
        val id = obj.getString("id")
        val title = obj.getString("title")
        val author = obj.getString("author")
        val rating = obj.optDouble("rating", 4.8)
        val reviewCount = obj.optString("reviewCount", "1 review")
        val pagesCount = obj.optInt("pagesCount", 350)
        val language = obj.optString("language", "English")
        val fileSize = obj.optString("fileSize", "12.0 MB")
        val coverResId = obj.optInt("coverResId", R.drawable.book_cover_ancient_code)
        val description = obj.optString("description", "")

        val genresList = mutableListOf<String>()
        val genresArr = obj.optJSONArray("genres")
        if (genresArr != null) {
            for (g in 0 until genresArr.length()) {
                genresList.add(genresArr.getString(g))
            }
        }

        val pagesList = mutableListOf<ReadingPage>()
        val pagesArr = obj.optJSONArray("pages")
        if (pagesArr != null && pagesArr.length() > 0) {
            for (p in 0 until pagesArr.length()) {
                val pObj = pagesArr.getJSONObject(p)
                pagesList.add(
                    ReadingPage(
                        pageNumber = pObj.optInt("pageNumber", p + 1),
                        chapterTitle = pObj.optString("chapterTitle", "Chapter 1"),
                        paragraph1 = pObj.optString("paragraph1", ""),
                        paragraph2 = pObj.optString("paragraph2", ""),
                        illustrationRes = if (pObj.has("illustrationRes")) pObj.getInt("illustrationRes") else null,
                        illustrationCaption = if (pObj.has("illustrationCaption") && !pObj.isNull("illustrationCaption")) pObj.getString("illustrationCaption") else null,
                        paragraph3 = if (pObj.has("paragraph3") && !pObj.isNull("paragraph3")) pObj.getString("paragraph3") else null,
                        paragraph4 = if (pObj.has("paragraph4") && !pObj.isNull("paragraph4")) pObj.getString("paragraph4") else null
                    )
                )
            }
        } else {
            pagesList.add(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Beginning",
                    paragraph1 = description,
                    paragraph2 = "Thank you for reading $title by $author.",
                    illustrationRes = coverResId,
                    illustrationCaption = "Frontispiece: $title"
                )
            )
        }

        val publisher = obj.optString("publisher", "")
        val frontCoverUri = if (obj.has("frontCoverUri") && !obj.isNull("frontCoverUri")) obj.getString("frontCoverUri") else null
        val backCoverUri = if (obj.has("backCoverUri") && !obj.isNull("backCoverUri")) obj.getString("backCoverUri") else null
        val pdfUri = if (obj.has("pdfUri") && !obj.isNull("pdfUri")) obj.getString("pdfUri") else null
        val pdfName = if (obj.has("pdfName") && !obj.isNull("pdfName")) obj.getString("pdfName") else null
        val status = obj.optString("status", "Active")

        return BookModel(
            id = id,
            title = title,
            author = author,
            rating = rating,
            reviewCount = reviewCount,
            pagesCount = pagesCount,
            language = language,
            fileSize = fileSize,
            coverResId = coverResId,
            description = description,
            genres = genresList,
            pages = pagesList,
            publisher = publisher,
            frontCoverUri = frontCoverUri,
            backCoverUri = backCoverUri,
            pdfUri = pdfUri,
            pdfName = pdfName,
            status = status
        )
    }

    fun loadCustomBooks(context: Context) {
        if (isLoaded) return
        val sp = context.getSharedPreferences("CustomBooksData", Context.MODE_PRIVATE)

        // Load deleted IDs
        val delSet = sp.getStringSet("deleted_book_ids", null)
        if (delSet != null) {
            deletedBookIds.clear()
            deletedBookIds.addAll(delSet)
        }

        // Load status overrides
        val statusJson = sp.getString("status_overrides_json", null)
        if (statusJson != null) {
            try {
                val sObj = org.json.JSONObject(statusJson)
                statusOverrides.clear()
                val keys = sObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    statusOverrides[k] = sObj.getString(k)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Load edited books
        val editedJson = sp.getString("edited_books_json", null)
        if (editedJson != null) {
            try {
                val eArr = org.json.JSONArray(editedJson)
                overriddenBooks.clear()
                for (i in 0 until eArr.length()) {
                    val b = jsonToBook(eArr.getJSONObject(i))
                    overriddenBooks[b.id] = b
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Load custom books
        val jsonString = sp.getString("saved_books_json", null)
        if (jsonString != null) {
            try {
                val jsonArray = org.json.JSONArray(jsonString)
                customBooks.clear()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    customBooks.add(jsonToBook(obj))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        isLoaded = true
    }

    fun saveCustomBooks(context: Context) {
        val sp = context.getSharedPreferences("CustomBooksData", Context.MODE_PRIVATE)

        // Custom books json
        val jsonArray = org.json.JSONArray()
        for (book in customBooks) {
            jsonArray.put(bookToJson(book))
        }

        // Edited default books json
        val editedArray = org.json.JSONArray()
        for (book in overriddenBooks.values) {
            editedArray.put(bookToJson(book))
        }

        // Status overrides json
        val sObj = org.json.JSONObject()
        for ((k, v) in statusOverrides) {
            sObj.put(k, v)
        }

        sp.edit {
            putString("saved_books_json", jsonArray.toString())
            putString("edited_books_json", editedArray.toString())
            putString("status_overrides_json", sObj.toString())
            putStringSet("deleted_book_ids", deletedBookIds.toSet())
        }
    }

    fun addBook(context: Context, book: BookModel) {
        loadCustomBooks(context)
        customBooks.add(0, book)
        deletedBookIds.remove(book.id)
        statusOverrides[book.id] = book.status
        saveCustomBooks(context)
    }

    fun updateBook(context: Context, updatedBook: BookModel) {
        loadCustomBooks(context)
        val customIndex = customBooks.indexOfFirst { it.id == updatedBook.id }
        if (customIndex != -1) {
            customBooks[customIndex] = updatedBook
        } else {
            overriddenBooks[updatedBook.id] = updatedBook
        }
        statusOverrides[updatedBook.id] = updatedBook.status
        saveCustomBooks(context)
    }

    fun updateBookStatus(context: Context, bookId: String, newStatus: String) {
        loadCustomBooks(context)
        statusOverrides[bookId] = newStatus
        val customIndex = customBooks.indexOfFirst { it.id == bookId }
        if (customIndex != -1) {
            customBooks[customIndex] = customBooks[customIndex].copy(status = newStatus)
        }
        val overridden = overriddenBooks[bookId]
        if (overridden != null) {
            overriddenBooks[bookId] = overridden.copy(status = newStatus)
        }
        saveCustomBooks(context)
    }

    fun deleteBook(context: Context, bookId: String): Boolean {
        loadCustomBooks(context)
        customBooks.removeAll { it.id == bookId }
        overriddenBooks.remove(bookId)
        statusOverrides.remove(bookId)
        deletedBookIds.add(bookId)
        saveCustomBooks(context)
        return true
    }

    fun getBooksByCategory(category: String): List<BookModel> {
        val cat = category.lowercase().trim()
        val result = activeBooks.filter { book ->
            book.genres.any { g ->
                val gLow = g.lowercase().trim()
                gLow == cat || gLow.contains(cat) ||
                (cat.contains("program") && gLow.contains("program")) ||
                (cat.contains("novel") && (gLow.contains("novel") || gLow.contains("fiction"))) ||
                (cat.contains("sci") && gLow.contains("sci")) ||
                (cat.contains("hist") && gLow.contains("hist")) ||
                (cat.contains("busi") && gLow.contains("busi")) ||
                (cat.contains("ai") && (gLow.contains("ai") || gLow.contains("intelligence")))
            } ||
            (cat.contains("program") && (book.id == "ancient_code" || book.id == "silent_algorithm" || book.id == "clean_code" || book.id == "pragmatic_programmer")) ||
            (cat.contains("novel") && (book.id == "great_gatsby" || book.id == "the_silent_patient" || book.id == "midnight_library" || book.id == "whispering_forest" || book.id == "the_hobbit")) ||
            (cat.contains("sci") && (book.id == "project_hail_mary" || book.id == "dune" || book.id == "quiet_valleys" || book.id == "brief_history_of_time")) ||
            (cat.contains("hist") && (book.id == "echoes_of_eternity" || book.id == "sapiens" || book.id == "guns_germs_steel")) ||
            (cat.contains("busi") && (book.id == "atomic_habits" || book.id == "momentum" || book.id == "focus_redefined" || book.id == "zero_to_one")) ||
            (cat.contains("ai") && (book.id == "silent_algorithm" || book.id == "life_3_0" || book.id == "superintelligence"))
        }

        return result
    }

    fun getBookById(id: String): BookModel {
        return books.find { it.id.equals(id, ignoreCase = true) }
            ?: books.find { it.title.contains(id, ignoreCase = true) }
            ?: books.firstOrNull()
            ?: BookModel(
                id = id.ifEmpty { "empty_id" },
                title = "Book Title",
                author = "Author",
                rating = 0.0,
                reviewCount = "0 reviews",
                pagesCount = 0,
                language = "English",
                fileSize = "0 MB",
                coverResId = R.drawable.book_cover_ancient_code,
                description = "No description available",
                genres = listOf("General"),
                pages = emptyList()
            )
    }

    fun getBookByTitle(title: String): BookModel {
        return books.find { it.title.equals(title, ignoreCase = true) }
            ?: books.find { it.title.contains(title, ignoreCase = true) }
            ?: books.firstOrNull()
            ?: BookModel(
                id = "empty_id",
                title = title.ifEmpty { "Book Title" },
                author = "Author",
                rating = 0.0,
                reviewCount = "0 reviews",
                pagesCount = 0,
                language = "English",
                fileSize = "0 MB",
                coverResId = R.drawable.book_cover_ancient_code,
                description = "No description available",
                genres = listOf("General"),
                pages = emptyList()
            )
    }

    fun getUserRating(context: Context, bookId: String): Double? {
        val sp = context.getSharedPreferences("UserBookRatings", Context.MODE_PRIVATE)
        if (sp.contains("rating_$bookId")) {
            return sp.getFloat("rating_$bookId", 0f).toDouble()
        }
        return null
    }

    fun submitBookRating(context: Context, bookId: String, userRating: Double) {
        val sp = context.getSharedPreferences("UserBookRatings", Context.MODE_PRIVATE)
        sp.edit().putFloat("rating_$bookId", userRating.toFloat()).apply()

        loadCustomBooks(context)
        val currentBook = getBookById(bookId)
        val baseRating = currentBook.rating
        val updatedRating = Math.round(((baseRating * 4 + userRating) / 5.0) * 10.0) / 10.0
        val updatedBook = currentBook.copy(
            rating = updatedRating
        )
        updateBook(context, updatedBook)
    }
}

