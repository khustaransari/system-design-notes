# Chapter 3 · Can Meera take the chat with her?

*The school ride project · 25 December 2026*  
[← Chapter 2 · Three computers, one socket each](../2026-12-24/README.md)

Meera took a step backwards before the white cable could pull her laptop off the table.

“There's a map by the classroom door,” she said. “I want to stand beside it and send you the name of the lane with the milk shop.”

“Take the cable out,” Kabir suggested. “The words stayed on my screen when I did that.”

Meera clicked the little plastic tab, pulled out the plug and walked to the map. Sure enough, the last message was still there.

She typed **It's Neem Lane** and clicked Send.

“Got it?”

“Got what?”

The old message lived in her laptop's memory. The new one needed a way out.

## One cable gets a different job

Meera switched on Wi-Fi. A list of names appeared. There was a printer, the school office and something called *Please Stop Printing Dinosaurs*.

“Which one is our blue switch?”

“None,” said their teacher. “Take a look at what's inside the clear lid of this box.”

She showed them a **wireless access point**. It had a socket for an Ethernet cable, a little radio and two thin metal strips. The strips were **antennas**. They let the radio send and receive signals through the air.

The teacher powered up the box. Meera plugged her loose white cable into it. The other end was still in port 3 of the switch.

“Wait,” said Kabir. “We got rid of the wire by plugging it back in?”

“Look where it ends now,” said Meera.

```mermaid
flowchart TD
    M["Meera at the map"] <-->|"Wi-Fi · radio waves"| P["Access point on the table"]
    P <-->|"White cable · port 3"| S["Blue switch"]
    S <-->|"Port 1"| A["Aanya"]
    S <-->|"Port 2"| K["Kabir"]
```

The wire ended on the table. Meera could keep walking.

## How the laptop found the box

The access point sent out little announcements called **beacons**. One piece of each announcement was the network name their teacher had chosen. A new line appeared on Meera's laptop.

**Ride Club**

Meera selected it and entered the club password. The laptop and the access point exchanged messages to check that she could join and set up keys. These keys let the two radios scramble the data for the trip through the air and make sense of it again at the other end. That's called **encryption**.

A warning popped up.

**Connected, no internet.**

“Oh, come on,” said Meera.

“Try the chat anyway,” said Aanya.

## The journey of two words

Their teacher had already set up the club chat to find the three computers on the local network. Meera sent **Neem Lane** to Aanya.

Inside the laptop, the chat app turned the letters into bytes, just as it had with *Hi*. This time the bytes went to the Wi-Fi radio.

The radio made an electrical signal change in a carefully timed pattern. In the antenna, electric charges moved back and forth. That produced **radio waves**, changes in electric and magnetic fields that spread through the room.

“Like ripples from a pebble?” asked Kabir.

“That's a good picture of spreading out,” said their teacher. “Water ripples need water. Radio waves can even cross empty space.”

At the box, the passing wave produced a tiny electrical signal in an antenna. The radio read the pattern and recovered the data. The access point checked the delivery and sent a short reply over the air.

“So Aanya's read it?” Meera asked.

“That reply only says the box got it. Watch port 3.”

The access point unpacked the Wi-Fi delivery and put the data into an Ethernet frame, the kind of delivery the switch understood. It sent the frame down the white cable. The switch already knew Aanya's address from her earlier messages, so it sent the frame out of port 1.

Aanya's computer turned the bytes back into words.

**Aanya:** Neem Lane. Got it. Which end?

That reply took the reverse trip. The switch had just learned that it could reach Meera's Wi-Fi address through port 3.

## A small mystery to solve

Their teacher kept the access point powered by its separate power adapter. She unplugged **only the white cable** from the switch.

Before you read on, trace the lines in the picture with a finger. Predict which of these three things still work.

1. Meera can see *Ride Club* on her laptop.
2. Meera can send a new chat message to Aanya.
3. Aanya can send a new chat message to Kabir.

<details>
<summary>See what the friends discovered</summary>

**1 and 3 still work.** The box is still broadcasting beacons. Aanya and Kabir still have a path through the switch. Meera's radio can reach the box, but the box has lost its only path to the wired computers.

</details>

The teacher plugged the cable back in. Meera walked behind a thick concrete pillar. Her next message took longer. When a signal is hard to hear, a radio may have to send a delivery again. The friends had traded the cable's short reach for the freedom to move, with a connection that could change as Meera walked.

**What they discovered:** Wi-Fi carried the message across the room. The access point joined that wireless trip to the wired part of their local network. The whole conversation worked without an internet connection.

Meera put a finger on the map. “The milk shop is here. But tomorrow morning I'll be at my house, three streets away. My laptop will be on our home network.”

She looked at the blue switch.

**Next chapter · Who carries a message from one network to another?**
