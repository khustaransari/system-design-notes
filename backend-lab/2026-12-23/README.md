# Chapter 1 · Can a wire carry the word Hi?

*The school ride project · 23 December 2026*

At 7:15 on Monday morning, Aanya was downstairs with her schoolbag. At 7:16, Kabir leaned out of the window next door.

“Why are you still here? I saved you a seat!”

“You said you'd knock if your dad could give me a lift.”

“I did. On the blue door.”

“Kabir. They painted our door green in August.”

That afternoon, the two neighbours took a problem to their school computer club. Could Aanya press a button at home to ask for a ride, and could Kabir send back a yes?

“First,” said their teacher, “see if you can get one word across this table.”

On the table sat two computers and a yellow cable. Both computers had Wi-Fi turned off. Neither had internet access.

## The first try

The cable had a clear plastic plug at each end. Aanya pushed one into the matching socket on each computer. Click. Click.

“That's an **Ethernet cable**,” said Kabir, reading the label. Ethernet is a set of rules that lets nearby machines exchange data. Inside this cable were thin copper wires twisted together in pairs.

A tiny light came on beside each plug. The computers had detected each other and agreed on a speed they could both use.

Aanya opened her writing app, typed **Hi** and pressed Enter.

“Well?” she asked.

“Lovely blank screen,” said Kabir.

She looked down at the little green light. “Then what did we just connect?”

“The computers,” said their teacher. “What did you tell your writing app to do?”

Aanya looked at the blinking cursor. It had dropped down one line.

“Oh. Exactly that.”

## A secret code with a problem

The teacher had already set up a little chat app on both machines. It knew how to find the other computer over the cable. They opened it and chose **Show message bytes**, a button that let them peek at how the app stored a message.

Aanya held Shift and tapped H. Under the key, a tiny switch changed the keyboard's electrical circuit. A chip in the keyboard noticed and reported which keys were down. The computer used its keyboard settings to work out that Aanya wanted a capital **H**.

Under the letter, the app showed **01001000**.

“Eight places,” said Kabir. “And only two choices in each.”

Each choice, a 0 or a 1, is called a **bit**. Eight bits together make one **byte**.

“Let's make up our own code,” Aanya said. “I'll use that pattern for *I need a ride*.”

Kabir grinned. “Too late. I just wrote it down as *I have a spare samosa*.”

They'd found a problem. Even if every bit reached Kabir perfectly, he could still get the wrong message.

Their chat apps used the same published rulebook, **UTF-8**. It tells a computer how to turn text into bytes. That step is called **encoding**. Reading the bytes back as text is **decoding**.

Aanya typed a small **i** after the H. Now they could see the whole word.

| Letter | Bits in its byte |
| --- | --- |
| H | `01001000` |
| i | `01101001` |

“Two bytes for this word,” said Aanya. “I can cover the letters and still read it.”

## What went through the copper?

This time she clicked **Send**.

The computer packed those two bytes together with extra information, including where the message should go and a way to check for damage. It passed the result to its **network card**, the electronics behind the cable socket.

The card made the electrical difference between the wires in a pair change in a carefully timed pattern. Those changes travelled along the copper. At the other end, Kabir's network card measured the changing signals and recovered the bits.

“Like tapping a rhythm on the desk?” asked Kabir.

“Yes, if we both know the rhythm,” said Aanya. She tapped twice. “But I bet there's no tiny drummer in there.”

Real Ethernet equipment follows precise rules for turning bits into signals. The zeros on the screen don't mean the cable simply switches off each time. The two cards know which patterns to send and how to read them.

```mermaid
flowchart TD
    A["Aanya types Hi"] --> B["Chat app encodes two bytes"]
    B --> C["Network card sends signals"]
    C -->|"Copper wires"| D["Kabir's card recovers the bits"]
    D --> E["Chat app decodes the bytes"]
    E --> F["Kabir reads Hi"]
```

Kabir's computer checked the delivery, took out the message bytes and handed them to the chat app. The app looked up those same two patterns in UTF-8. On his screen appeared **Hi**.

Kabir pulled the cable out. The word stayed on his screen.

“Good,” he said. “I was half expecting the H to slide back out.”

The message was already in his computer's memory. The cable had finished its job.

## Try their paper experiment

Draw eight boxes on a piece of paper. Copy `01001000` into them, one digit per box. Give the paper to a friend. Tell them to use the table above. Now give a second friend the same paper but tell them that this pattern means *spare samosa*.

**Did either friend receive a damaged message?**

No. They received identical bits. They used different rules to read them. That is why a working wire and a shared code both matter.

**What they discovered:** Two computers can exchange a message without the internet. The cable carries electrical signals. The apps on either end agree on what the recovered bits mean.

Aanya plugged the cable back in and typed, “Room for me tomorrow?”

“Yes,” Kabir replied.

Then Meera arrived with a third computer. “Can you ask for me too?”

Aanya inspected the backs of both computers. One socket each. Both full.

**Next chapter · How do you connect three computers when each has just one socket?**

---

[Earlier standalone exercise about a website timeout](../2026-12-22/README.md) · Optional reading. This story starts here.
