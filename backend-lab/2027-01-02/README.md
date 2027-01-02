# Chapter 11 · Who gets the yellow van? (The data link layer)

*The school ride project · 2 January 2027*  
[← Chapter 10 · How do bits actually travel?](../2027-01-01/README.md)

The link light was green again. Nisha turned over the second slip. “Data link layer,” she read. “Let's give it a job.”

Aanya had promised Kabir a picture of the yellow van that would pick them up for school. The club had three computers plugged into a switch, a box that passes messages between nearby machines. Nisha was using the third one.

“Send the picture to me,” Kabir said.

“Easy.” Aanya drew eight boxes on yesterday's paper strip. She filled in `01001000`, the H of their old greeting, Hi. A tiny test before the big picture.

Nisha played the switch. She took the strip and held out both hands, one towards each of the other computers.

“Which way?”

“Kabir's way!”

“Show me where it says that.”

Aanya turned the strip over. The back was blank.

## An address for this part of the trip

They stuck a paper label on each cable end. A for Aanya, K for Kabir, N for Nisha. Aanya wrote **To K, from A** before her H.

“Why write your own name?” Kabir asked.

“Try answering me without it.”

On their real computers, the part that connects each computer to the cable is called a **network card**. Each connection uses a local label called a **MAC address**. MAC stands for *media access control*. An Ethernet address looks like `02:00:00:00:00:0B`. Their paper letters were short stand-ins. The address belongs to a connection, so it doesn't tell you the name of the person at the keyboard.

The computers already knew each other's local addresses from their earlier chat. Aanya sent Hi again.

The network card put the information into a **frame**, one piece of data wrapped with details for the trip across this local network. Think of an envelope. On the wire, even the address and the wrapping travel as bits.

```text
One Ethernet frame (simplified, read left to right)
+------+--------+------+----------------+-------------+
| To K | From A | Type | Carried data   | Error check |
+------+--------+------+----------------+-------------+
                       ^ includes “Hi”

Aanya ── port 1 ── [switch] ── port 2 ── Kabir
                       |
                     port 3
                       |
                     Nisha
```

The **type** tells the receiver what kind of information is inside so it can hand it to the right part of its software. The diagram leaves out some details, including extra space Ethernet adds to very short frames.

Nisha drew three little sockets on the switch. “A socket on this box is called a **port**. Yesterday we pulled out the cable. Imagine we also switched the box off and on. Its list of addresses is empty. Where does the first frame go?”

## The switch learns by looking backwards

“To port 2,” Kabir guessed.

“How does the box know you're there yet?”

He looked at the empty list. “Oh.”

The first frame came in on port 1. The switch read **from A** and remembered *A is on port 1*. It looked up **to K**. No entry yet. In their little network it sent a copy out of both other ports.

Nisha's card saw a destination that wasn't its own and normally ignored that copy. Kabir's card accepted his.

Kabir replied. His frame entered on port 2. Now the switch learned *K is on port 2*. It already knew A, so it sent the reply only to port 1.

“Now send the van!”

This time, the switch knew where to send the frames carrying the picture. Learning saves other computers from receiving so many unnecessary copies. The price is that the switch has to remember addresses and sometimes send extra copies while it learns. Old entries expire so the box can adapt when devices move.

## The van with a missing wheel

Nisha drew a yellow van on a scrap of paper. While passing it to Kabir, she folded one wheel out of sight.

“Imagine a disturbance changed some bits on the cable. How would your card know?”

“Send a second picture so I can compare them?”

“That would take twice as much space. Can we send a smaller clue?”

At the end of each Ethernet frame the sender puts a short check value called the **frame check sequence**, or **FCS**. The sending electronics calculate it from the bits in the addresses, type and data, including any padding. The receiving electronics do the same calculation. If the results disagree, the receiver discards the damaged frame. A bad frame can be dropped at the switch before it even reaches Kabir.

The check takes just four bytes. A byte is eight bits. It catches many kinds of damage, but it can't tell Kabir which wheel to put back. Ordinary wired Ethernet doesn't ask for a fresh copy at this step. If the picture needs a missing piece sent again, another part of the system must arrange that.

## Try it with yesterday's H

Write `01001000` on paper. Count the ones and write **2** beside it. Now cover the original and hand a friend `01001001` with the same check number. Will they notice?

**Yes.** They count three ones. Now try `10001000`. Two bits changed places, but the count is still two. Your friend could miss the change. Real Ethernet uses a much stronger calculation called a *cyclic redundancy check*. Counting ones is just a paper demonstration of why a small clue helps and why its design matters.

The whole yellow van appeared on Kabir's screen, wheels and all. He saved it beside the school timetable.

**What they discovered:** The physical layer carries bits. The data link layer groups them into frames, gives them local addresses and checks for damage. Ethernet is one way to do those jobs.

Just then Kabir's mum called from the school office. “Can you send me the picture too?”

Aanya looked at their switch. “There's no cable here with the school on the other end. Whose address do I put on the first frame?”

**Next chapter · The network layer — how does a message cross from our network to another one?**
