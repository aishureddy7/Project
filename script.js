const bird = document.getElementById('bird');
const startButton = document.getElementById('start-button');
const gameContainer = document.getElementById('game-container');
const overlay = document.getElementById('game-over-overlay');
const finalScore = document.getElementById('final-score');
const restartBtn = document.getElementById('restart-btn');
const quitBtn = document.getElementById('quit-btn');
const clouds = document.querySelectorAll('.cloud');
const bg1 = document.getElementById('bg1');
const bg2 = document.getElementById('bg2');

const jumpSound = document.getElementById('jump-sound');
const hitSound = document.getElementById('hit-sound');

let birdTop = 250;
let birdLeft = 50;
let gravity = 1;
let baseSpeed = 1.2;
let gameSpeed = baseSpeed;
let isGameOver = false;
let gameStarted = false;
let pipesPassed = 0;

// Bird animation frames
const birdFrames = ["bird1.png", "bird2.png", "bird3.png"];
let birdFrameIndex = 0;

// Animate bird flap
function animateBird(){
    if(!isGameOver && gameStarted){
        birdFrameIndex = (birdFrameIndex + 1) % birdFrames.length;
        bird.src = birdFrames[birdFrameIndex];
        setTimeout(animateBird, 200); // flap every 0.2s
    }
}

// Initialize game
function initializeGame(){
    birdTop = 250; isGameOver=false; gameStarted=true; pipesPassed=0; gameSpeed=baseSpeed;
    bird.style.top = birdTop + "px"; overlay.style.display="none";
    resetPipes();
    animateBird();
}

// Bird jump
function jump(){
    if(!isGameOver && gameStarted){
        birdTop -= 40;
        if(birdTop <0) birdTop=0;
        bird.style.top=birdTop + "px";
        jumpSound.play();
    }
}

// Gravity
function applyGravity(){
    if(!isGameOver && gameStarted){
        birdTop += gravity;
        if(birdTop > 560) birdTop=560;
        bird.style.top = birdTop + "px";
    }
}

// Move pipes, clouds, background (parallax)
function movePipes(){
    const pipes = document.querySelectorAll('.pipe');
    pipes.forEach(pipe => {
        let pipeLeft = parseInt(pipe.style.left);
        if(pipeLeft > -60){
            pipe.style.left = (pipeLeft - gameSpeed) + "px";
        } else {
            const gap = 180;
            const pipeHeight = Math.floor(Math.random() * 200) + 80;
            if(pipe.classList.contains("top")) {
                pipe.style.height = (600 - pipeHeight - gap) + "px";
                pipe.style.top = (600 - parseInt(pipe.style.height)) + "px";
            } else pipe.style.height = pipeHeight + "px";
            pipe.style.left="400px";
            pipesPassed++;
            if(pipesPassed % 6 === 0) gameSpeed +=0.3;
        }
    });

    // Move clouds slowly
    clouds.forEach(cloud => {
        let cloudLeft = parseInt(cloud.style.left);
        cloudLeft -= 0.5;
        if(cloudLeft < -100) cloudLeft = 400;
        cloud.style.left = cloudLeft + "px";
    });

    // Parallax backgrounds
    bg1.style.backgroundPositionX = `${parseInt(bg1.style.backgroundPositionX || 0) - 0.5}px`;
    bg2.style.backgroundPositionX = `${parseInt(bg2.style.backgroundPositionX || 0) - 1}px`;
}

// Collision detection
function detectCollision(){
    const pipes = document.querySelectorAll('.pipe');
    pipes.forEach(pipe => {
        let pipeLeft=parseInt(pipe.style.left);
        let pipeTop=parseInt(pipe.style.top);
        let pipeHeight=parseInt(pipe.style.height);
        if(birdLeft+40>pipeLeft && birdLeft<pipeLeft+60){
            if(birdTop<pipeTop+pipeHeight && birdTop+40>pipeTop) gameOver();
        }
    });
    if(birdTop<=0 || birdTop>=560) gameOver();
}

// Game over
function gameOver(){
    isGameOver=true; gameStarted=false;
    hitSound.play();
    finalScore.textContent = `Your Score: ${pipesPassed}`;
    overlay.style.display="flex";
}

// Reset pipes
function resetPipes(){
    const pipes=document.querySelectorAll('.pipe');
    pipes.forEach(pipe=>{
        pipe.style.left="400px";
        pipe.style.height = pipe.classList.contains("top") ? "250px" : "150px";
        if(pipe.classList.contains("top")) pipe.style.top="350px";
    });
}

// Game loop
function gameLoop(){
    if(!isGameOver && gameStarted){
        applyGravity();
        movePipes();
        detectCollision();
        requestAnimationFrame(gameLoop);
    }
}

// Start/Restart/Quit
startButton.addEventListener("click",()=>{if(!gameStarted){initializeGame(); gameLoop();}});
restartBtn.addEventListener("click",()=>{initializeGame(); gameLoop();});
quitBtn.addEventListener("click",()=>{overlay.style.display="none"; gameStarted=false;});
document.addEventListener("keydown", e=>{if(e.code==="Space") jump();});
