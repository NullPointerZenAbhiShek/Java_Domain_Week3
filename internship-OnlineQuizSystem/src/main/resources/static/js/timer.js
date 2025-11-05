let time = 60; // 60 seconds timer

const timerDisplay = document.createElement("div");
timerDisplay.style.fontSize = "18px";
timerDisplay.style.color = "red";
timerDisplay.style.marginBottom = "20px";
timerDisplay.style.textAlign = "center";
document.body.prepend(timerDisplay);

const countdown = setInterval(() => {
  timerDisplay.textContent = "⏳ Time left: " + time + " seconds";
  time--;
  if (time < 0) {
    clearInterval(countdown);
    alert("⏰ Time is up! Submitting quiz automatically.");
    document.querySelector("form").submit();
  }
}, 1000);
