@echo on
set i=1
set max=%1
rmdir /s /q target
rmdir /s /q Report

:loop
echo iteration %i%
call mvn verify

rem mkdir testing\log_%i%
rem copy target\log testing\log_%i%

mkdir Report\SinglePageReport_%i%
copy target\site\serenity\serenity-summary.html Report\SinglePageReport_%i%

ping 127.0.0.1 -n 10 > nul

set /A i+=1

if %i% GTR %max% (
    goto endloop
) else (
    goto loop
)

:endloop
echo done loop %1
pause
