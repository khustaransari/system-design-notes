# Chapter 5 · Where does the wire from home go?

*The school ride project · 27 December 2026*  
[← Chapter 4 · Who carries a message from one network to another?](../2026-12-26/README.md)

Kabir arrived at Meera’s house with a ball of kitchen string.

“It’s exactly ten metres long,” he said. “Let’s measure the distance to school.”

They made it from the dining table to the front gate. They could still see the table. They couldn’t even see the milk shop.

“Say we bought enough cable,” said Aanya. “Where would we plug in the end at school?”

“And what happens when the first bus turns the corner?” Meera asked.

They wound up the string.

Just then Meera’s dad called from the hall. “The internet’s working again!”

“Again?” said Kabir. “Who fixed it?”

“The woman at the gate. Quick, you can still catch her.”

## A wire they already had

Nisha was putting a yellow meter back in her bag. She worked for the family’s **internet service provider**, or **ISP**. That’s the company the family pays to connect their home network to other networks.

“We need a wire to school,” said Aanya.

“Show me the first wire you’d use,” said Nisha.

Meera led them back inside. She pointed at the black box with two antennas. “My laptop talks to this over Wi-Fi. Dad calls it the router.”

“Good. Now follow the short blue cable with your eyes.”

It ran from a socket marked **WAN** on the black box to a small white box behind a photograph. WAN means *wide area network*. Here it marked the router’s way out towards the provider.

A much thinner cable left the white box and disappeared into the wall.

“Does that go to school?” asked Meera.

“It goes towards our equipment,” said Nisha. “What do you think travels inside it?”

“Electricity,” Kabir said. “We saw that in the classroom.”

Nisha shook her head. “Light.”

## The little white box

Inside the thin cable was **optical fibre**, a very fine strand of glass with a special layer around it that keeps light travelling along the strand.

The white box was an **optical network terminal**, usually called an **ONT**. *Optical* means it uses light. *Terminal* means this is where the provider’s fibre connection ends inside the house.

“Let’s see if I can make it do something,” said Meera.

She opened the school’s public lunch menu. She had never opened that page on this laptop before. A small green light beside the blue cable flickered.

“Is that the light going to school?”

“That green one is just an indicator for us,” said Nisha. “The light inside the fibre is invisible to our eyes. Always leave the plug in. Never look into the end.”

Nisha borrowed Kabir’s string and laid it along the table. Aanya put the sugar bowl at one end for the provider’s equipment. Kabir made the white box out of a folded napkin.

“Talk me through the menu request,” said Nisha.

Meera slid a paper packet towards the napkin. “My laptop sends the request by radio to the black box. Its router looks at the destination and chooses the way out. Then electrical signals carry the data down the blue cable.”

“Now I’m the ONT,” said Kabir. He put the paper under the napkin. “Somehow I turn electricity into light.”

“Inside the real box, circuits read the data,” said Nisha. “They arrange it in the format our fibre equipment expects. Then they control a tiny laser. It sends a very fast pattern of light into the glass.”

At the provider’s end, a **light detector** makes a small electrical current that changes with the arriving light. Circuits read those changes and recover the data.

“Does the lunch menu come back on a second strand?” asked Aanya.

“On this connection both directions share one strand. We use two different kinds of invisible light. Think of them as two colours. A filter separates them.”

Kabir turned the paper over and slid it back towards Meera.

**Friday · Rajma rice**

“That part I understand,” he said.

```mermaid
flowchart TD
    M["Meera’s laptop"] <-->|"Wi-Fi radio"| H["Black box · access point and router"]
    A["Dad’s wired computer"] <-->|"Local Ethernet cable"| H
    H <-->|"Blue cable · electrical signals"| T["White box · ONT"]
    T <-->|"Glass fibre · light both ways"| P["Provider’s optical equipment"]
    P <--> R["Provider’s network"]
```

## Why Dad could still print

“Wait,” Meera said. “This morning Dad couldn’t open the menu, but he printed my ride list over Wi-Fi. How?”

**Try it on paper.** Cover the line between the ONT and the provider with a finger. Imagine the printer is connected to the same black box as Meera, and it accepts print jobs directly. Which trip can still finish? A print job from Meera’s laptop, or a request for a brand-new menu from school?

<details>
<summary>Check your prediction</summary>

The print job can stay inside the house. The menu request needs the missing connection. The Wi-Fi radio can keep working even when the ONT receives no light from outside.

Nisha had measured a weak light signal at the gate. She repaired a loose connection there. Nobody had changed the Wi-Fi password.

</details>

“At our flat, there’s only one box,” said Aanya.

“Sometimes the ONT, router, switch and Wi-Fi access point share one case,” said Nisha. “Fewer plugs to find space for. With separate boxes, you can change your Wi-Fi equipment and leave the fibre connection alone.”

Kabir’s house had a different arrangement again. A round metal cable brought in the service. A **cable modem** put data onto electrical signals suited to that cable and read the signals coming back. It did the job of connecting his router to the provider over a different kind of line.

**What they discovered**  
The family already had a path out of the house. Their router chose that path. The ONT carried the data between the electrical cable at home and the provider’s glass fibre.

Outside, Nisha pointed to a little grey box high on a pole. Thin cables ran to several houses. A single thicker cable headed down Neem Lane.

Meera counted the houses. “If we all ask for the menu at once, how do our messages take turns?”

**Next chapter · Can twelve houses share one strand of glass?**
