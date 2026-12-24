# Chapter 2 · Three computers, one socket each

*The school ride project · 24 December 2026*  
[← Chapter 1 · Can a wire carry the word Hi?](../2026-12-23/README.md)

“Have you got room for two?” Meera asked.

“I'll ask Kabir,” said Aanya.

“Wait. I want to ask him myself.”

Meera pulled the yellow cable out of Aanya's computer and clicked it into hers. The little green light came on. She sent Kabir a message in the computer club's chat app.

**Meera:** Can I come too?

**Kabir:** Yes. Meet us at the green door.

“Which green door?” asked Aanya.

Kabir pointed at his screen. “Didn't you get my message?”

Aanya held up the empty socket on her computer.

## The box with five holes

Their teacher put a blue box on the table. It had five sockets, a power cord and a strip of masking tape that said **SWITCH**.

“Where's the switch?” Kabir asked, turning it upside down.

“That's what the whole box is called.”

An **Ethernet switch** lets several devices exchange messages over cables. Each socket on it is called a **port**. Inside, a small electronic chip decides which ports should send out a copy of each delivery.

They plugged the box into power. Aanya ran the yellow cable from her computer to port 1. Kabir borrowed a second cable for port 2. Meera found a third for port 3.

```mermaid
flowchart TB
    S["Ethernet switch"]
    S <-->|"Port 1 · yellow cable"| A["Aanya"]
    S <-->|"Port 2 · blue cable"| K["Kabir"]
    S <-->|"Port 3 · white cable"| M["Meera"]
```

Each computer still used just one socket. Now all three could stay connected. They had built a **local network**, a group of devices that could talk to each other right there in the room. The internet was still off.

“Fine,” said Meera. “Which button tells the box I'm on number three?”

There were no buttons.

## A very short memory game

Their teacher handed each of them a card. Aanya got **A**, Kabir got **K**, and Meera got **M**.

“Pretend you're the network cards inside your computers. I'll be the switch. My notebook is empty.”

Real network cards use much longer labels called **MAC addresses**. For example, one might be `02:00:00:00:00:0A`. The letters on the cards were just short names for the game.

Aanya wrote a note, folded it and marked the outside **From A · To K**. She slid it to the teacher through the gap beside the yellow cable.

“I know where Kabir is,” Aanya said. “He's right there.”

“I only know which port your note came in on,” said the teacher. She wrote **A → 1** in her notebook.

“Why did you write down *my* address? It's going to him!”

“Because I just learned how to get a reply back to you.”

The teacher had no entry for K yet. So she passed a copy to each of the other connected ports, 2 and 3. Kabir opened his. Meera saw **To K** and put hers aside.

On a real cable, the delivery is called a **frame**. It carries both addresses along with the data. A switch can read the addresses without understanding the words in the chat. When it doesn't know the destination yet, sending copies out the other eligible ports is called **flooding**. A computer's network card normally ignores a frame addressed only to someone else. That filtering alone can't keep a secret.

Now Kabir sent **From K · To A** through port 2.

The teacher wrote **K → 2**, looked up A and slid the reply to port 1 alone.

Meera leaned over. “Why am I still missing from your book?”

“You haven't *sent* me anything yet.”

Meera passed in **From M · To K**. The teacher wrote **M → 3** and handed the note straight to Kabir.

| Address learned from a sender | Port where it arrived |
| --- | --- |
| A | 1 |
| K | 2 |
| M | 3 |

The chip in the real switch keeps a table like this in its memory. It receives electrical signals, reads the frame and sends fresh signals along the chosen cable. In the club, the computers could have exchanged background messages before anyone typed. That's why the teacher used paper to show exactly what happens with an empty table.

## Your turn

Cover the table. Move Meera's cable from port 3 to port 5 in the drawing. Meera sends a message to Aanya. Then Kabir sends one to Meera.

**Which port gets Kabir's message?** Write your prediction before reading on.

<details>
<summary>Check your answer</summary>

**Port 5.** Meera's outgoing message taught the switch that M is now on port 5. Kabir can keep using the same destination address. He doesn't need to know which socket she moved to.

</details>

## One last test

They went back to the chat app. Kabir sent each friend the same directions. This time both screens showed **Green door beside the milk shop. 7:15.**

“Perfect,” said Meera. She picked up her laptop to show their teacher. The white cable pulled tight before she'd taken two steps.

**What they discovered:** A switch learns where devices are by watching messages arrive. An extra cable gave everyone a connection, but it also tied each person to the table.

**Next chapter · Could Meera carry her laptop across the room and stay connected without that cable?**
