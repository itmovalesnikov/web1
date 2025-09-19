#!/bin/sh
rsync -r --delete helios/httpd/ helios:~/httpd
rsync -r --delete target/web1-0.1.0.jar helios:~/