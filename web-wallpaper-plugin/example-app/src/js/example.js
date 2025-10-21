import { WebWallPaper } from 'web-wallpaper-plugin';

window.testEcho = () => {
    const inputValue = document.getElementById("echoInput").value;
    WebWallPaper.echo({ value: inputValue })
}
