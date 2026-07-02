function aplicarMascaraCPF(value) {
    return value
        .replace(/\D/g, '')
        .replace(/(\d{3})(\d)/, '$1.$2')
        .replace(/(\d{3})(\d)/, '$1.$2')
        .replace(/(\d{3})(\d{1,2})/, '$1-$2')
        .replace(/(-\d{2})\d+?$/, '$1');
}

function aplicarMascaraCEP(value) {
    return value
        .replace(/\D/g, '')
        .replace(/(\d{5})(\d)/, '$1-$2')
        .replace(/(-\d{3})\d+?$/, '$1');
}

document.addEventListener('DOMContentLoaded', function () {

    const cpfInput = document.querySelector('#cpf');
    const cepInput = document.querySelector('#cep');

    if (cpfInput) {
        cpfInput.addEventListener('input', function (e) {
            e.target.value = aplicarMascaraCPF(e.target.value);
        });
    }

    if (cepInput) {
        cepInput.addEventListener('input', function (e) {
            e.target.value = aplicarMascaraCEP(e.target.value);
        });
    }

});