function searchByName() {
  let name = document.querySelector('#searchName').value.trim();
  if (name === '') {
    alert('Please, enter a name to search');
    return;
  }
  window.location.href = `/composer/${encodeURIComponent(name)}`;
}

function searchByNationality() {
  let nationality = document.querySelector('#searchNationality').value.trim();
  if (nationality === '') {
    alert('Please, enter a nationality to search');
    return;
  }
  window.location.href = `/search/nationality/${encodeURIComponent(
    nationality
  )}`;
}

function compareComposers() {
  const c1 = document.getElementById('composer1').value;
  const c2 = document.getElementById('composer2').value;
  if (!c1 || !c2) {
    alert('Please, select both composers.');
    return;
  }
  if (c1 === c2) {
    alert('Please, select different composers.');
    return;
  }

  window.location.href = `/whoIsOlder/${encodeURIComponent(
    c1
  )}/${encodeURIComponent(c2)}`;
}

document
  .querySelector('#searchName')
  .addEventListener('keypress', function (e) {
    if (e.key === 'Enter') {
      searchByName();
    }
  });

document
  .querySelector('#searchNationality')
  .addEventListener('keypress', function (e) {
    if (e.key === 'Enter') {
      searchByNationality();
    }
  });
