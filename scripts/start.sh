#!/bin/bash
#$1: listening port for TestServer
#$2: numHosts
#optional args:
#-h <IP address of TestServer>: IP Address of TestServer
#--nopurge: deactivates purge
#-pResults <percentageRequiredResults>: percentage of received results prior to perform evaluation (e.g. 50 means 50%, 75 means 75%)
#--remoteMode: Server will run in different computers (or more than one Server in a single computer but this computer having the same internal and external IP address)
#--localMode: (default running mode. If no mode is specified it will suppose local mode) all Serves will run in the same computers
#--menu: run in menu mode
#--logResults: appends the result of the each execution to a file named as the groupId
#-path <path>: path to directory where store results (if --logResults is activated)
#--remoteTestServer: indicates that the TestServer runs in a different computer that Servers
#--noremove: deactivates the generation by simulation of operations that remove recipes

# killall java

sleep 1

# Classpath separator depends on the platform running Java:
# Git Bash / MSYS / Cygwin on Windows use ';', Linux and WSL use ':'.
case "$(uname -s)" in
	MINGW*|MSYS*|CYGWIN*) CP="../bin;../lib/*" ;;
	*) CP="../bin:../lib/*" ;;
esac

LOCAL_TEST_SERVER="true"
PHASE1="false"
for TOKEN in $*
do
	if [ $TOKEN = "--remoteTestServer" ]; then
		LOCAL_TEST_SERVER="false"
	fi
	if [ $TOKEN = "--phase1" ]; then
		PHASE1="true"
	fi
done

if [ $PHASE1 = "true" ]; then
# phase 1
	java -cp "$CP" recipes_service.test.Phase1TestServer $* &
	sleep 1
#	java -cp ../bin:../../LSim-libraries/* recipes_service.Phase1 $*
	java -cp "$CP" recipes_service.Phase1 $* 
else
	# phase 2 to 4
	if [ $LOCAL_TEST_SERVER = "true" ]; then
		java -cp "$CP" recipes_service.test.TestServer $* &
		sleep 1
	fi

	sleep 1

	java -cp "$CP" recipes_service.test.SendArgsToTestServer $*

	sleep 3

	for (( i = 0 ; i < $2; i++ ))
	do
		if [ $2 -le 4 ]; then
			# runs each java process in a different terminal window when possible
			if command -v gnome-terminal >/dev/null 2>&1; then
				gnome-terminal -x java -cp "$CP" recipes_service.Server $* &
			elif command -v cmd.exe >/dev/null 2>&1; then
				# Git Bash on Windows: open a native console window per server
				cmd.exe //c start "" java -cp "$CP" recipes_service.Server $*
			else
				java -cp "$CP" recipes_service.Server $* &
			fi
		else
			# runs all java processes in the same terminal emulator window
			java -cp "$CP" recipes_service.Server $* &
		fi
	done
fi

wait

