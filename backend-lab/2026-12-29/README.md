# Chapter 7 · How does a message leave our provider’s network?

*The school ride project · 29 December 2026*  
[← Chapter 6 · Can twelve houses share one strand of glass?](../2026-12-28/README.md)

Meera still had her pencil on the OLT, the box where the light from their street arrived.

“Draw a line to school,” said Kabir. “It’s right across the railway tracks.”

Meera drew it. The line was shorter than her thumbnail.

“Who owns that bit of glass?” asked Nisha.

Kabir looked out of the window. “I was hoping you did.”

“Our company’s cable turns left at the station. The school’s internet company runs its cable down the other side. They could pass within a finger’s width of each other and still have no way to share a message.”

Meera rubbed out the line. A little grey scar stayed on the paper.

## A ticket to the wrong place

Tomorrow the school van would leave from one of two gates. The children needed the gate number before they could finish their ride request. The school kept the answer on a computer that answered questions from outside the school.

Nisha gave them two lengths of wool and a roll of bus tickets. “Let’s build a little model. Aanya, you run Neem Net, our company. Kabir, you run School Link. Meera, you’re sending the question.”

Meera wrote *Which gate?* on a ticket and handed it to Aanya.

Aanya slid the ticket along her green wool until she reached the end. Kabir’s blue wool lay across the table.

“Pass it to me,” Kabir said.

“Where? You have three ends!”

One went to school, one to a bakery and one to the library. Nobody wanted a van full of children turning up for bread.

They needed two things. A place where the companies had connected their equipment, and directions for which messages to send across that connection.

Nisha put her lunch box at the far end of the table. “Both companies have equipment in a building near the market. Put one end of each colour here.”

“But the market is *farther* than the school,” Aanya said.

“Exactly. Try it.”

## What happens at the market

On their map each company had a **router** at the market. That’s a machine that chooses where to send a message next. A short cable joined the two routers. The companies had agreed to carry traffic for each other’s customers over it. That arrangement is called **peering**.

```mermaid
flowchart TD
    A["Meera’s home"] -->|"shared fibre"| B["Neem Net · OLT"]
    B -->|"through Neem Net"| C["Neem Net router at the market"]
    C -->|"direct link"| D["School Link router at the market"]
    D -->|"through School Link"| E["School computer"]
    C -->|"another link"| F["Other destinations"]
```

Kabir handed Aanya a slip. *For the school, send it to me here.* Aanya gave him one back. *For Neem Lane, send it to me here.*

“Do the real machines know our street names?” Meera asked.

“They use numbers called **IP addresses**. They help a message find its destination. A network can tell its neighbour which groups of addresses it can reach. The neighbour can keep those directions in a table.”

For their game, the school had number 42. Kabir’s slip covered numbers 40 to 49. Meera added **To 42** to her ticket.

This time Aanya checked the slip, slid the ticket to the market and handed it across. Kabir took it to school. Back came the answer. *Blue Gate. Bring your lunch.*

“Who added that last bit?” asked Aanya.

Kabir quietly closed the lunch box.

The wool showed the path. In real life, the light from Neem Lane ends at the OLT. Its receiver turns the pattern of light into electrical signals. The equipment reads the bits and sends the data onward. At the market, a router looks up the destination number, picks an outgoing connection and sends a fresh signal over it. On a fibre link, a tiny light source makes the new pattern.

“So the same question gets there,” Meera said, “but the light that left my house doesn’t have to go the whole way.”

## Try a broken link

Cover the direct link on the drawing with your finger. Suppose the other link goes to a company that can deliver messages to the bakery **only**. Can the question still reach number 42?

<details>
<summary>Check your prediction</summary>

No. A spare cable helps only if there’s a usable path to the school through it. Now change the other company’s card to say it also reaches numbers 40 to 49. Once Neem Net learns and uses that route, the question can travel again.

</details>

That other company could charge Neem Net to carry messages onward. Buying that service is called **transit**. It can give a small provider a way to reach many networks. A direct link can save a busy pair of neighbours money, but somebody still has to pay for the equipment and keep it working.

**What they discovered**  
A message can cross from one internet company to another where their equipment connects. The routers need directions for the destination. The shortest line on a map might have no cable at all.

Aanya wrote *Blue Gate* on their ride request. Then a new picture appeared on the school page. It showed a bright yellow van drawn by a class at their partner school in Sri Lanka.

Kabir stretched the blue wool to the edge of the map. “I can draw the rest. But who put a cable through the sea?”

**Next chapter · How does a message cross the ocean?**
