(() => {
  const form = document.querySelector('#registrationForm');
  const password = document.querySelector('#password');
  const confirmPassword = document.querySelector('#confirmPassword');
  const message = document.querySelector('#formMessage');

  function validatePasswordMatch() {
    const matches = confirmPassword.value === password.value;
    confirmPassword.setCustomValidity(matches ? '' : 'Passwords must match.');
  }

  password.addEventListener('input', validatePasswordMatch);
  confirmPassword.addEventListener('input', validatePasswordMatch);

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    validatePasswordMatch();
    form.classList.add('was-validated');

    if (!form.checkValidity()) {
      form.querySelector(':invalid')?.focus();
      message.className = 'form-alert alert alert-danger';
      message.textContent = 'Please review the highlighted fields and try again.';
      return;
    }

    message.className = 'form-alert alert alert-success';
    message.textContent = 'Thanks! Your demo profile is ready. No information was saved or sent.';
    form.reset();
    form.classList.remove('was-validated');
  });

  form.addEventListener('reset', () => {
    window.requestAnimationFrame(() => {
      form.classList.remove('was-validated');
      confirmPassword.setCustomValidity('');
      message.className = 'form-alert alert d-none';
      message.textContent = '';
    });
  });
})();
