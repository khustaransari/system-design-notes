# Chapter 6 · Can twelve houses share one strand of glass?

*The school ride project · 28 December 2026*  
[← Chapter 5 · Where does the wire from home go?](../2026-12-27/README.md)

“Twelve houses,” Meera repeated, looking up at the grey box on Neem Lane. “If all twelve of us ask for the school menu at once, who goes first?”

“The person who clicks first,” said Kabir.

“Even if two people click at the same time?” Aanya asked.

Kabir looked at his watch. “I’d like a different question.”

Nisha, the technician who had fixed Meera’s connection, opened her notebook. “Let’s try it with your ride requests. I’ll be the receiver at the internet company. Each of you tell me your pickup gate when I tap my pen.”

Tap.

“BLUE GATE!”

“BACK GATE!”

“Did somebody say black gate?” asked Nisha.

There was no black gate. They’d have missed their ride.

## Who gives the signal?

“Easy,” said Kabir. “Put somebody in that grey box to give us turns.”

“Somebody very small,” said Meera.

Nisha drew what was inside. On this street the box held an **optical splitter**. That’s a little device with one glass path on one side and several on the other. Light coming from the internet company spreads across the branches. Each house receives a weaker copy of the signal.

Going the other way, light from those branches joins the same path back to the company.

“The splitter has no clock, no plug and no idea whose turn it is,” Nisha said.

“Then who heard ‘black gate’?”

“Nobody hears a voice inside glass. That was our game. In the real equipment, a detector measures incoming light. If two homes send bursts of light that overlap there, the detector can have trouble telling the two patterns apart.”

She tapped the far end of her drawing.

```mermaid
flowchart TD
    O["Provider’s equipment · OLT"] <-->|"One shared fibre"| S["Splitter on Neem Lane"]
    S <-->|"Branch 1"| M["Meera’s white box · ONT"]
    S <-->|"Branch 2"| A["Aanya’s ONT"]
    S <-->|"Ten more branches"| H["Ten other ONTs"]
    M --- R["Meera’s home router"]
    A --- T["Aanya’s home router"]
```

The company’s box was called an **optical line terminal**, or **OLT**. It kept the clock. Each home had its own **ONT**, the little box that could send and receive light.

“The OLT sends out a timetable,” Nisha said. “Each home box reads the instructions meant for it. They tell it when to start sending and how long it can send. That little turn is called a **time slot**.”

Aanya imagined a queue of twelve children with their hands up. “What if nobody at number six wants a ride?”

“A busy house can get a longer turn when others are quiet. The boxes can tell the OLT how much data they have waiting.”

## A race they wanted to lose

Nisha drew two houses. One was close to the company. The other was farther down the road.

“Give them different turns,” said Kabir. “Problem solved.”

“Nearly. Light is fast, but the longer trip still takes more time.”

**Try it with a pencil.** Draw a clock with numbered ticks. These are pretend travel times. Aanya’s signal takes three ticks to arrive. Meera’s takes one. Aanya sends at tick 1. Meera sends at tick 3. Do they arrive separately?

<details>
<summary>Check the finish line</summary>

Aanya arrives at 1 + 3 = 4. Meera arrives at 3 + 1 = 4. Different starts, same finish! If Meera starts at tick 5 instead, her signal arrives at tick 6. In this game each signal lasts one tick, so there’s room between them.

</details>

“The real OLT measures how long a signal takes to go out to each home box and back,” said Nisha. “It uses those measurements to adjust the timing. It even leaves tiny gaps between bursts.”

“So it’s the arrival times that matter,” said Aanya.

They tried the gate game again. Meera held up a hand. Aanya spoke. A pause. Then Kabir spoke.

Nisha wrote **Blue Gate** and **Back Gate** on separate lines.

“One long strand for twelve houses saves a lot of glass and digging,” Meera said. “What if all twelve houses have a big video to send?”

“Then some data waits in the home boxes. There’s only so much the shared line can carry each second.”

Kabir wrote a note beside their ride button. *Show ‘waiting’ until we hear back.* He didn’t want anyone walking to the gate just because they’d pressed a button.

**What they discovered**  
The splitter joins the paths. The provider’s equipment gives each home a turn so the light patterns arrive separately.

Nisha shut her notebook. “Now your message has reached our building.”

Aanya looked towards school. “But you’re on this side of the railway line. School is on the other side. And their internet bill has a different company’s name on it.”

Meera put the tip of her pencil on the OLT. “Where do I draw the next line?”

**Next chapter · How does a message leave our provider’s network?**
