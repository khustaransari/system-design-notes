# Chapter 9 · Where do the computers that serve the internet live?

*The school ride project · 31 December 2026*  
[← Chapter 8 · How does a message cross the ocean?](../2026-12-30/README.md)

“Who keeps that yellow van picture ready for us?” Aanya asked the next morning.

Kabir had put their own drawing of a school gate on his laptop. He used a little file-sharing program so Aanya could ask his computer for the picture from her own laptop. Both computers were connected to their home network.

“Try opening it tomorrow morning,” he said.

The next day, Aanya pressed the button to get the picture. Nothing arrived.

Kabir looked at his closed laptop. “Oh! It ran out of battery.”

## A computer that waits for requests

A computer running a program that waits for requests and sends back answers is acting as a **server**. The computer or program making the request is a **client**. These names describe jobs, not different kinds of magic machines. Even Kabir's laptop can be a server.

When Aanya asked for the picture, her program sent a message through the network. Kabir's file-sharing program needed to be awake to read that message, find the picture on his storage (where files stay even when power is off) and send its bytes back. While his laptop was off, that process could not happen.

“So let's leave your laptop plugged in forever,” Aanya suggested.

“What if the power goes out? Or the internet connection breaks? And imagine thirty classes asking for a ride at once!”

Their little experiment was fine for two people, but they wanted a dependable place to run their future ride program.

## A home for servers

Nisha showed them a photograph of a **data centre**: a building set up to house and run many computers.

“Think of a library with rows of shelves,” she said. “Except these shelves are called **racks**, and they hold computers. The computers don't store books on the shelves. Each has electronic parts and storage.”

The building also has network equipment connecting the computers to one another and to outside networks. Some computers run programs that answer requests. Others may store information. The equipment needs a steady supply of electricity and ways to remove heat.

    Aanya's laptop (client)
           |
      home network
           |
    internet networks
           |
    [data centre network equipment]
           |
    [rack: server computer]
           |  reads stored picture
           +----> [storage]
           |
           +----> reply goes back to Aanya

    Building services: electricity + heat removal

“Why does it get hot?” asked Kabir.

“When the electronic parts work, they use electrical energy. Some of that energy becomes heat. If heat builds up, the parts may slow down or shut off to protect themselves.”

Fans, air-conditioning equipment or liquid-cooling systems help move heat away. Data centres can also use batteries and backup generators to keep equipment operating during power interruptions. These arrangements vary from building to building.

“Do all websites have their own building?” Aanya asked.

“No,” said Nisha. “Many organisations share buildings and network equipment. Some rent computers or computing capacity. Some operate their own. And a small service can even run at home.”

## The same request, one more stop

They drew a plan for the school ride service. For now, the service would only answer with their drawing of a yellow van.

Aanya's computer would send a request. Routers and other network equipment would forward the message toward the network containing the server. The server's network card would receive data, its program would read the request and find the file, and the computer would send the answer back.

The machines in the data centre are not the whole internet. They are destinations on it. They need the network to reach other computers, just as their laptops do.

“What if everybody asks for the van picture at once?” Kabir said.

“One server has limited memory, processing speed and network capacity. If too many requests come in, answers may slow down or fail. More equipment can help, but that costs money and takes electricity. Even a data centre can lose power, connectivity or a computer. A building alone does not guarantee that a service will always work.”

They wrote down a new goal: first build something that works for one person; later measure what happens when more people use it.

## Try it with paper

Draw a phone, a router and a server. Put a paper labelled “van picture” beside the server.

Ask a friend to act as the server. Send a paper request along the arrows. Then have your friend turn away, pretending the server lost power. Can the router produce the picture on its own in this game?

<details>
<summary>Check your prediction</summary>

No. In this simple setup, the router forwards messages; it does not have the requested picture. The server must be available to answer. Some real networks also have computers that keep temporary copies of popular files, but that is a separate idea for later.

</details>

**What they discovered**  
A server is a computer or program that answers requests. Data centres provide a place, power, cooling and network connections for many such computers. That helps keep services available, but reliability still needs careful design.

Kabir looked at their map of copper cables, radio links, switches, routers, fibre and servers.

“We know where our message goes,” he said. “But how can we explain everything the computers do without getting lost?”

Nisha took seven slips of paper from her notebook. “Let's divide the journey into jobs. Tomorrow we'll start with the job at the very bottom: moving bits through the real world.”

**Next chapter · The physical layer: how do bits actually travel?**
