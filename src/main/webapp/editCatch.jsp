<form action="editCatch" method="post">
    <input type="hidden" name="id" value="${catchLog.id}" />

    <label for="species">Species:</label>
    <input type="text" id="species" name="species" value="${catchLog.species}" required />

    <label for="weight">Weight (lbs):</label>
    <input type="number" step="0.01" id="weight" name="weight" value="${catchLog.weight}" required />

    <label for="lengthIn">Length (in):</label>
    <input type="number" step="0.1" id="lengthIn" name="lengthIn" value="${catchLog.lengthIn}" />

    <label for="lureUsed">Lure Used:</label>
    <input type="text" id="lureUsed" name="lureUsed" value="${catchLog.lureUsed}" />

    <label for="latitude">Latitude:</label>
    <input type="number" step="any" id="latitude" name="latitude" value="${catchLog.latitude}" />

    <label for="longitude">Longitude:</label>
    <input type="number" step="any" id="longitude" name="longitude" value="${catchLog.longitude}" />

    <label for="caughtAt">Caught At:</label>
    <input type="datetime-local" id="caughtAt" name="caughtAt" value="${catchLog.caughtAt}" />

    <label for="notes">Notes:</label>
    <textarea id="notes" name="notes">${catchLog.notes}</textarea>

    <button type="submit">Save Changes</button>
    <a href="catchDetails?id=${catchLog.id}">Cancel</a>
</form>