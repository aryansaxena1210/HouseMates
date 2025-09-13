package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple Hello World Controller to display the string returned
 *
 * @author Vivek Bengre
 */

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }

    @GetMapping("/{key}")
    public String welcome(@PathVariable String key) {
        if (key.equals("secret")) {
            return "Before the Leak:<br>" +
                    "<br>" +
                    "2001 (Post-9/11):<br>" +
                    "U.S. government expands surveillance through the Patriot Act. The NSA begins mass data collection, including domestic communications, under the justification of counterterrorism.<br>" +
                    "<br>" +
                    "2007–2012:<br>" +
                    "Snowden works as a contractor for the CIA, then Dell, and eventually Booz Allen Hamilton, giving him access to classified NSA programs.<br>" +
                    "<br>" +
                    "Snowden becomes increasingly disillusioned with the scope of global surveillance, particularly programs like PRISM, which involved data from companies like Google, Facebook, and Apple.<br>" +
                    "<br>" +
                    "\uD83D\uDD39 June 2013: The Leak<br>" +
                    "<br>" +
                    "Early June 2013:<br>" +
                    "Snowden meets journalists Glenn Greenwald, Laura Poitras, and Ewen MacAskill in Hong Kong after passing classified documents to them.<br>" +
                    "<br>" +
                    "June 5, 2013:<br>" +
                    "The Guardian publishes the first story: the NSA is collecting Verizon phone metadata from millions of Americans.<br>" +
                    "<br>" +
                    "June 6–9, 2013:<br>" +
                    "More stories drop about PRISM and other surveillance tools. Snowden reveals himself publicly in a video interview.<br>" +
                    "<br>" +
                    "\uD83D\uDD39 Aftermath (2013–2015):<br>" +
                    "<br>" +
                    "June 14, 2013:<br>" +
                    "U.S. Department of Justice charges Snowden with theft of government property and violations of the Espionage Act.<br>" +
                    "<br>" +
                    "June 23, 2013:<br>" +
                    "Snowden leaves Hong Kong for Moscow, aiming for Latin America, but gets stuck in Russia after the U.S. cancels his passport.<br>" +
                    "<br>" +
                    "August 2013:<br>" +
                    "Russia grants Snowden temporary asylum.<br>" +
                    "<br>" +
                    "2013–2015:<br>" +
                    "Major global fallout:<br>" +
                    "<br>" +
                    "Massive public debate over privacy vs. security.<br>" +
                    "<br>" +
                    "Tech companies increase encryption efforts.<br>" +
                    "<br>" +
                    "U.S. courts and international bodies review surveillance programs.<br>" +
                    "<br>" +
                    "\uD83D\uDD39 Long-Term Effects:<br>" +
                    "<br>" +
                    "2015:<br>" +
                    "The USA Freedom Act is passed, ending the NSA’s bulk collection of phone metadata.<br>" +
                    "<br>" +
                    "2016–present:<br>" +
                    "<br>" +
                    "Snowden remains in Russia (granted permanent residency in 2020).<br>" +
                    "<br>" +
                    "In 2022, he was granted Russian citizenship by Vladimir Putin.<br>" +
                    "<br>" +
                    "Ongoing global debates on surveillance, whistleblowing, and privacy." +
                    "<br>" +
                    "Some consider him a hero, others a traitor.";
        } else if (key.equals("super_secret")) {
            return ("The Juice Box Surveillance Scandal<br>" +
                    "(Codename: Operation StrawWatch)<br>" +
                    "<br>" +
                    "Before the Leak:<br>" +
                    "<br>" +
                    "1983 (Reagan Era):<br>" +
                    "Rumors begin swirling in cafeteria circles that juice boxes are \"too quiet to be trusted.\" Government nutrition programs suddenly expand their presence in public schools.<br>" +
                    "<br>" +
                    "1994:<br>" +
                    "Capri Sun introduces a \"clear bottom\" pouch. Supposedly to see the juice… but insiders whisper it's to “verify uplink functionality.”<br>" +
                    "<br>" +
                    "2001 (Post-9/11):<br>" +
                    "In the wake of the Patriot Act, a little-known amendment allows \"temporary surveillance-enabling packaging in child-safe consumables.\" The clause is buried under Section 9, Subsection C of the “Lunch Equity Reform Act.”<br>" +
                    "<br>" +
                    "2007–2012:<br>" +
                    "An unnamed cafeteria worker (later code-named \"Lunchlad-eaks\") starts to question why every school fridge is stocked with juice boxes, but rarely restocked—yet the stock never seems to run out.<br>" +
                    "<br>" +
                    "June 2013: The Leak<br>" +
                    "<br>" +
                    "June 3, 2013:<br>" +
                    "\"Lunchlad-eaks\" slips a flash drive into a carton of Hi-C. Hidden beneath the juice is a .doc file titled 'fruit_snack_fraud_finalFINAL(3).docx'.<br>" +
                    "<br>" +
                    "June 5, 2013:<br>" +
                    "The file is leaked to Snackleaks.org, revealing that juice boxes are embedded with micro-straw parabolic microphones and a miniature juice-powered transmitter.<br>" +
                    "<br>" +
                    "June 6–9, 2013:<br>" +
                    "The following revelations surface:<br>" +
                    "- Minute Maid has been quietly sharing “slurping analytics” with third parties.<br>" +
                    "- Strawberry Kiwi flavors contain more data-collection sugar.<br>" +
                    "- Juice box expiration dates are actually refresh cycles for embedded firmware.<br>" +
                    "<br>" +
                    "June 10, 2013:<br>" +
                    "School officials nationwide begin confiscating juice boxes. Black markets spring up where kids trade for \"clean\" thermoses.<br>" +
                    "<br>" +
                    "Aftermath (2013–2015):<br>" +
                    "<br>" +
                    "July 2013:<br>" +
                    "The Department of Education issues a statement:<br>" +
                    "\"We can neither confirm nor deny the role of boxed beverages in the national security of snack time.\"<br>" +
                    "<br>" +
                    "August 2013:<br>" +
                    "All cafeteria trays are equipped with “Privacy Napkins” — rated to block 95% of known juice box frequencies.<br>" +
                    "<br>" +
                    "2014–2015:<br>" +
                    "A group of fourth graders sues the school district under the Snacktution, their self-written charter of food privacy rights.<br>" +
                    "<br>" +
                    "Long-Term Effects:<br>" +
                    "<br>" +
                    "2016:<br>" +
                    "Thermos adoption rates spike. Juice box sales plummet 73%. One brave student tries to smuggle a juice box by disguising it as a milk carton. It leaks. All trust is lost.<br>" +
                    "<br>" +
                    "2020:<br>" +
                    "Operation StrawWatch is declassified during a food service audit. Schools are required to label any drinkable item with:<br>" +
                    "\"WARNING: May record snack-time chatter.\"<br>" +
                    "<br>" +
                    "2022–Present:<br>" +
                    "- Juice-free zones established in high schools.<br>" +
                    "- Tech companies introduce encrypted hydration pouches.<br>" +
                    "- Tinfoil straw hats become a fashion statement (and counter-surveillance device).<br>");
        }
        else{
            return "You are not one of us, move along.";
        }
    }
}

