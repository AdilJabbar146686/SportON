@echo off
echo Setting up network configuration for mobile access...

REM Allow Apache through firewall for local network
netsh advfirewall firewall add rule name="Allow Apache HTTP" dir=in action=allow protocol=TCP localport=80 remoteip=192.168.1.0/24

REM Allow all traffic from local network
netsh advfirewall firewall add rule name="Allow Local Network" dir=in action=allow remoteip=192.168.1.0/24

REM Enable network discovery
netsh advfirewall firewall set rule group="Network Discovery" new enable=Yes

echo Network configuration completed!
echo Your server should now be accessible from mobile devices at: http://192.168.1.9/
echo.
echo Test on mobile browser: http://192.168.1.9/mobile/test_connection
pause


