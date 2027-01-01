# Chapter 10 · How do bits actually travel? (The physical layer)

*The school ride project · 1 January 2027*  
[← Chapter 9 · Where do the computers that serve the internet live?](../2026-12-31/README.md)

At the computer club, Aanya found a note beside Kabir's bag: “Can you send the yellow van picture again?”

They had already followed their future ride request from the house to a data centre on a map. But they still couldn't explain everything that happened inside the machines.

Nisha laid seven paper slips on the desk.

“Imagine dividing the work into seven jobs. Each job can use the one below it. This is a teaching map called the **OSI model** (Open Systems Interconnection). Real networks often group some of these jobs differently. Our messages don't literally pass through seven separate boxes.”

She turned over the bottom slip. It said **Physical layer (layer 1)**.

“Today we will follow just this job: carrying bits from one end of a link to the other.”

## The rhythm problem

Aanya and Kabir went back to their first Ethernet cable. Aanya remembered that the letter H could be represented in UTF-8 as `01001000`.

“Let me invent a simpler way to send those bits,” she said. On paper she drew eight equal spaces. A mark meant one, a blank meant zero.

Kabir looked at the paper when she covered the lines dividing the spaces. “Is that long blank three zeros or four?”

“Ah,” said Aanya. “We need to agree on when to look.”

They drew eight boxes again, each representing one unit of time. Now their imaginary receiver knew when to check for a mark.

    Time slot:       1 2 3 4 5 6 7 8
    Bits:            0 1 0 0 1 0 0 0
    Paper model:     _ X _ _ X _ _ _
                     |             |
                 start           end

This paper game is a simplified model, not a real Ethernet signal. An actual receiver must find the timing and recognise patterns even when many bits are alike.

## What actually happens in the cable?

The electronics at each end have a part called a **PHY**, short for physical-layer device. It converts information from a computer's network electronics into signals suitable for the link, and converts received signals back.

Inside an Ethernet cable, pairs of copper wires carry changing electrical signals. The receiver measures the changing difference between the paired wires. It uses the agreed signalling rules to recover the transmitted bits. The rules can use several signal levels and patterns, rather than simply making a high voltage mean 1 and a low voltage mean 0.

The machines can also use known signal patterns to help establish timing and a working link. Exactly how depends on the Ethernet version.

“Does a copper wire know that the bits mean H?” asked Kabir.

“No. The physical layer does not need to know whether they're part of a letter, a drawing, or an address. It just has to carry them.”

    Sender computer                        Receiver computer
    [Network electronics]                  [Network electronics]
            | bits                                 ^ recovered bits
            v                                      |
          [PHY] ===== changing signals ========> [PHY]
                       copper cable (one link)

A signal does not have to be electrical. A fibre link uses changing light, while a Wi-Fi link uses changing radio waves. These are different ways to perform the physical-layer job.

## When the link stops working

Kabir unplugged one end of the Ethernet cable while their chat program was open. The link light went out. Aanya's next message did not get through.

“Could we just send faster?” she asked.

“Not without a working connection.”

They plugged it back in, waited for the link light to return, and tried again. This time the message arrived.

Even when a cable is connected, signals can get weaker over distance or be disturbed by other electrical signals. Equipment and cables are designed for certain speeds and distances. A longer or damaged cable, poor connector, or incompatible equipment may cause unreliable communication or no link at all. The receiver might also recover incorrect bits; detecting a damaged message is a job we'll meet in the next chapter.

Going faster means more information can cross per second, but the equipment needs to distinguish signal patterns reliably. That is why buying a faster computer alone does not automatically make every network connection faster.

## Try it safely with a pencil

Make a strip of eight equal boxes. Ask a friend to write a mark in each box for 1 and leave it blank for 0. Read the bits back.

Now ask them to hide the box borders while leaving the marks visible. Can you always tell how many zero slots were between marks?

<details>
<summary>Check your prediction</summary>

No. Without knowing the slot positions or timing, an unmarked space might stand for different numbers of zeros. Real physical-layer equipment follows precise signalling and timing rules so receivers can recover bits. This experiment uses paper to illustrate the timing problem; it is not a way to construct an electrical signal.

</details>

**What they discovered:** Layer 1 is about signals crossing a physical link: the medium, the signalling rules, timing and recovery of bits. It does not choose the destination computer or understand the message.

The link light was now green again. Kabir pointed to the third computer they had connected through a switch earlier.

“All those computers can receive bits. How does the switch know which computer should get our message? And how does Kabir's computer notice if a few bits were damaged?”

Nisha turned over the next slip.

**Next chapter · The data link layer: how do we put bits into a frame for a local delivery?**
