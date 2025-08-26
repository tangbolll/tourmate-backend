@echo off

SET INQUIRY_ID=%~1
SET ANSWER_CONTENT=%~2

IF "%INQUIRY_ID%"=="" GOTO :Usage
IF "%ANSWER_CONTENT%"=="" GOTO :Usage

SET "JSON_PAYLOAD_FILE=%TEMP%\inquiry_answer_%RANDOM%.json"
ECHO { > "%JSON_PAYLOAD_FILE%"
ECHO   "inquiryId": %INQUIRY_ID%, >> "%JSON_PAYLOAD_FILE%"
ECHO   "answerContent": "%ANSWER_CONTENT%" >> "%JSON_PAYLOAD_FILE%"
ECHO } >> "%JSON_PAYLOAD_FILE%"

curl -X PUT http://localhost:8080/api/inquiries/answer ^
-H "Content-Type: application/json; charset=UTF-8" ^
-d "@%JSON_PAYLOAD_FILE%"

DEL "%JSON_PAYLOAD_FILE%"

GOTO :EOF

:Usage
ECHO Usage: %0 ^<inquiry_id^> ^<answer_content^>
EXIT /B 1