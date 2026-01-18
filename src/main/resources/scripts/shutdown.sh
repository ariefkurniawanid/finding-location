#!/bin/sh

APP_NAME=finding-location

if [ ! -r pid ]; then
	echo "not running"
	exit
fi

pid=`cat pid`
echo "checking pid $pid"
ps -fp $pid | grep $APP_NAME > /dev/null
if [ $? -eq 0 ]; then
	echo "stopping"
	kill -9 $pid
	echo "done"
else
	echo "not running"
fi
