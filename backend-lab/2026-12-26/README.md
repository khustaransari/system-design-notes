# Chapter 4 · Who carries a message from one network to another?

*The school ride project · 26 December 2026*  
[← Chapter 3 · Can Meera take the chat with her?](../2026-12-25/README.md)

At breakfast, Aanya found a folded note under her door.

**Milk shop end. Seven thirty. Meera.**

On the back, in smaller letters, Meera had written, **I tried the chat first.**

“Three streets on a bicycle,” she told them later. “And I had all four Wi-Fi bars!”

Kabir had a plan. “We could put a bigger antenna on the school box.”

“But I was already connected to the box at home,” said Meera. “How does *that* box know where Aanya is?”

Their teacher pulled two desks apart. “Let's make your three streets fit in this gap.”

## Two streets on two desks

On the left desk they put the access point and Meera's laptop. On the right they put the blue switch, Aanya's computer and Kabir's computer. Each desk had its own little network. They called them Milk Shop and School.

Their teacher gave each computer an **IP address**, a number that helps a message travel across networks. IP stands for Internet Protocol. A protocol is a set of rules the machines agree to follow.

She set up one simple rule for this experiment. The first three parts of each address named the network. The last part picked a device on it.

Meera copied two addresses onto her palm.

| Computer | Network part | Device part | Whole address |
|---|---|---|---|
| Meera | 192.168.10 | 7 | `192.168.10.7` |
| Aanya | 192.168.20 | 7 | `192.168.20.7` |

“Two number sevens?” she asked.

“Like house seven on two different streets,” said Aanya.

The street names were just a picture in their heads. The computers actually compared numbers. A setting called a **network mask** told them which bits to compare. Their teacher had chosen the first 24 bits, or three bytes. Other networks can use a different number.

Meera typed Aanya's whole address into the chat's **Send to** box. She typed **Milk shop end**.

The laptop compared the two network parts. They differed. It checked its list of ways out. The list had no way to reach School.

“Did the message fall in the gap?” asked Kabir.

“It didn't even leave my laptop,” said Meera.

## A box with a foot on each street

Their teacher lent them a **router**, a device that reads a destination IP address and chooses where to send the data next.

Kabir plugged the access point's white cable into one socket on the router. Aanya ran a second cable from another socket to the blue switch. The teacher had set those sockets up as two separate connections. Each had its own address.

```mermaid
flowchart TD
    M["Meera · 192.168.10.7"] <-->|"Wi-Fi"| W["Milk Shop access point"]
    W <-->|"White cable"| L["Router left · 192.168.10.1"]
    L <-->|"Inside the router · choose an exit"| R["Router right · 192.168.20.1"]
    R <-->|"Second cable"| S["School switch"]
    S <--> A["Aanya · 192.168.20.7"]
    S <--> K["Kabir · 192.168.20.8"]
```

Meera set her **default gateway** to `192.168.10.1`. That's the nearby device her laptop should try when it has no more specific way to reach a destination.

“Should I change the address in the chat to the router's number too?”

“Then who would know you meant me?” asked Aanya.

Meera left the chat address alone and pressed Send.

## Two addresses doing different jobs

The laptop put the message bytes into an **IP packet**, a little bundle with a source and a destination. The destination was still Aanya's `192.168.20.7`.

For the first short trip, the laptop needed the local address of the router's left socket. It asked nearby devices, “Who has 192.168.10.1?” The router replied with its network card's local address, the same kind of address the blue switch remembers.

The laptop sent the packet by radio through the access point. The access point sent it along the white cable inside an Ethernet frame addressed to the router.

Inside the router, circuits read the electrical signals and recovered the frame. The router took out the packet and looked up the destination in its **routing table**, a list of networks and the exits that lead to them.

| To reach | Use |
|---|---|
| 192.168.10 with any last number | Left socket |
| 192.168.20 with any last number | Right socket |

The router found Aanya's local card address on the right network. It put the packet into a **fresh frame**, this time addressed to her card. The right socket sent electrical signals down the second cable. The switch delivered the frame to Aanya.

**Milk shop end** appeared on her screen.

“Got it!” Aanya typed back.

Meera waited. Nothing.

## Can you find the missing step?

Trace the diagram backwards. Aanya can already chat with Kabir. Only Meera has been given a default gateway. Which number should Aanya use to reach her?

<details>
<summary>See Kabir's first guess and the answer</summary>

“Copy Meera's setting,” Kabir said. “Use 192.168.10.1.”

Aanya pointed to the gap. “I'd already have to cross over to get there.”

She chose **192.168.20.1**, the socket on her own network. Now her reply could reach the router. The router chose its left socket and sent the packet towards Meera.

**Got it!** appeared beside the milk shop on Meera's map.

</details>

They could have put everyone back on one network. That was easier for three friends. Keeping the desks separate meant the little “Who has this address?” questions stayed on their own side. The price was that both sides needed to know a way out.

**What they discovered**  
A switch delivers a frame within a local network. A router carries a packet between networks. Even a two-word conversation needs a path back.

Meera unwound the second cable. It barely reached the classroom door.

“Our two desks work,” she said. “But who's going to run this all the way down Neem Lane?”

**Next chapter · Where does the wire from home go?**
