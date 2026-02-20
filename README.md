# Minecraft ModernWorld Plugin

This plugin is my private package I use on my private minecraft paper server to
add to my minecraft world new game mechanics I need. This includes the following
features (up to now):

## Auto Planter

An observer observing a growable plant having a composter ontop of it will
destroy and replant the plant and dropping it's normal drops when grown
full out.

## Breaker Laser

An observer observing when a lever is activated, having lava at the redstone
output, will consume the lava as fuel and mining in that direction a 3x3
tunnel of 30 blocks length and dropping all the natural drops of the mined
area.

## Furnace Item Uplift

If two chests are vertically connected by copper rods, having a furnace inbetween
and allowing one hopper under and over the furnace, and the furnace is currently
smelting items, 8 items are transfered per second from the lower chest into the
upper chest.

## Storage Database

This is the heart of this plugin.

It adds the capability to maintain multiple databases to store infinitly many
items virtually. You can configure in the databases.yml file which databases
to maintain and in the created configuration file for that database a
password for it.

Items can be *uploaded* into a database by putting them into a trapped chest,
named by the destination database. Every minute, all items will be flushed
from thoose trapped chests into their respective database storage.

To see what items are currently in the database and getting items from there,
you must create a written book, with title of the database name and with
content only the password of the database written on the first page in the first line.
By attempting to read the book, the inventory dialog will be opened to browse
a sorted list of items in your database and getting them from there by clicking
on the stack you want.
