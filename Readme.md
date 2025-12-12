# Automation Setup
    JAVA (not earlier than jdk1.8), 
    MAVEN, Git
    ECLIPSE (note: to install/launch market place smoothly - disable myapps & proxy settings)
    Browsers and Drivers (Chrome, Edge, Safari)

# Test URL https://ip/example.com

# Steps to start webserver service through cmnd line
    C:\Users\xxxx>ssh root@ 
    eg., ssh root@ip
## to stop web server service: 
    root@xxxx:~#<service jar path> stop 
    eg., /etc/init.d/webserver stop
## to run service(webserver): 
    root@xxxx:~#<service jar path> start 
    eg., /etc/init.d/webserver start
## to check status of webserver service: 
    root@xxxx:~#<service jar path> status 
    eg., /etc/init.d/webserver status
## for pid details: 
    root@xxxx:~# ps-aux | grep java
## to kill ps:
    root@xxxx:~# kill

# Localhost setup in Windows

## Setup and RUN
    Nomachine
    Configure and open system ip(eg., ip)
    Run relevant services mosquitto/webserver/idmservice

# Git SSH key configuration
    Install Git
    open git bash and enter "ssh-keygen"
    note: copy ssh key from path/.ssh/id_rsa.pub
    Add SSH Key in GITLab - GITLab > Preference > SSH Keys > Enter SSH Key in Key text box and Add the key

# Git Commands
    $ git clone <git branch ssh key>
    $ cd <cloned folder path>
    $ git checkout
    $ git status
    $git diff
    $ git add .
    $git commit -m "comments"
    $git pull
    $ push
    for new branch creation $ git checkout -b branch
    for new branch push $ git push --set-upstream origin branch

# Steps to Execute through IDE
    RUN Runner files as Junit
    Note: clean project and target folder before run

# Steps to Execute through command line
    note: Run in 100% display scale from system settings for fullpage screenshots 
    mvn clean verify

# Reporting
    Serenity reports + screenshots (serenity reports will be generated only through command line)

    Full Report: /target/site/serenity/index.html
    Full Report as reach based single page application
    Single Page HTML Summary: /target/site/serenity/serenity-summary.html
    cucumber report
    Note: serenity report generates through mvn command line only, so alternative for junit run is cucumber report

# Folder Structure
    pom.xml
    src/main/java
    src/test/java
    TestRunners and supporting code
    src/test/resource
    Features and supporting files

# Framework details
      * Application - web ui
      * Framework Stack - srenitybdd + cucumber + junit
      * pom structure and mapping - testrunners -> feaure files -> step definitions ->pagestep->pagefactory
      * Testdata - .properties
      * Multibrowser support - chrome, edge, safari
      * Supports Headless mode
      * Exception Handling - Asserts, try catch, timeouts
      * Logging - log4j
      * Reports - Screenshots, serenity: Full Report, Full Report As React Based Single Page Application, single page html
        summary, custom fields of report, cucumber report
      * Handling failed tests - Cucumber rerun
      * References
      * HP-ALM integration
      * logout cleanup code on test failures for app sesson limit management - handling by @after scenario
      * simulator integration - through api response to get user mode
      * serenity bdd supports only junit not Tesetng. so parallel tests supports only feature wise not scenario wise
      * script to run for execution environment - qascript.bat/qascript.sh
      * Utilities - Certificate utils, Excel utils, reusable methods, constants, log4j setup

# learning sources
    https://www.youtube.com/playlist?list=PL6flErFppaj1QiJgD--kO_lipQJBT_V63
    your first web test | serenity bdd users manual (serenity-bdd.github.io) 

# Steps to run script for execution environment
    ubuntu@ubuntu-virtual-machine:~/acmautomation_setup1/automation$ start /b qascript.bat 5 > console_1_9aug2000.txt
    ubuntu@ubuntu-virtual-machine:~/acmautomation_setup1/automation$ ./qascript.sh 100 > console_1_9aug2000.txt