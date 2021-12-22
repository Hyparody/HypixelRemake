cd goliath
CALL .\node_modules\.bin\ng build --aot=true
cd ../goliath-login
CALL .\node_modules\.bin\ng build --aot=true
cd ..

xcopy .\goliath\dist\goliath ..\web\assets /s /y
xcopy ..\web\assets\index.html ..\web\WEB-INF\main.html /y
del ..\web\assets\index.html

xcopy .\goliath-login\dist\goliath-login ..\web\login\assets /s /y
xcopy ..\web\login\assets\index.html ..\web\WEB-INF\login.html /y
del ..\web\login\assets\index.html