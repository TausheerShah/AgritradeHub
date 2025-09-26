// email validation code 
function ch() {
    var email = document.getElementById('email').value;
    var pemail = /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,6}$/;
    if (pemail.test(email)) {
        document.getElementById('msg').innerText = "Valid Email .";
        document.getElementById('msg').style.color = "green";
    }
    else {
        document.getElementById('msg').innerText = "Invalid Email .";
        document.getElementById('msg').style.color = "red";
    }
}
// stats
const sections = document.querySelectorAll('.intro, .goals, .stats');

const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
        if (entry.isIntersecting) {
            entry.target.classList.add('fade-in');
        }
    });
}, {
    threshold: 0.3
});

sections.forEach(sec => observer.observe(sec));

