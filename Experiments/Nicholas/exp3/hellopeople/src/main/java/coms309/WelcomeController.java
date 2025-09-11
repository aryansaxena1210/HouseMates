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
        }
        else return "Wrong password";
    }
}
