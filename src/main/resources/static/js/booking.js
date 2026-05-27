// Booking functionality with dynamic doctor and slot selection

document.addEventListener('DOMContentLoaded', function() {
    const specialtySelect = document.getElementById('specialty');
    const doctorStep = document.getElementById('doctorStep');
    const dateStep = document.getElementById('dateStep');
    const doctorList = document.getElementById('doctorList');
    const appointmentDateInput = document.getElementById('appointmentDate');
    const appointmentTimeSelect = document.getElementById('appointmentTime');
    const selectedDoctorIdInput = document.getElementById('selectedDoctorId');

    let selectedDoctor = null;

    // Set minimum date to today
    const today = new Date().toISOString().split('T')[0];
    if (appointmentDateInput) {
        appointmentDateInput.setAttribute('min', today);
    }

    // Handle specialty selection
    if (specialtySelect) {
        specialtySelect.addEventListener('change', function() {
            const specialty = this.value;
            if (specialty) {
                loadDoctorsBySpecialty(specialty);
            } else {
                doctorStep.style.display = 'none';
                dateStep.style.display = 'none';
            }
        });
    }

    // Load doctors by specialty
    function loadDoctorsBySpecialty(specialty) {
        fetch(`/api/doctors/specialty/${encodeURIComponent(specialty)}`)
            .then(response => response.json())
            .then(doctors => {
                displayDoctors(doctors);
                doctorStep.style.display = 'block';
                dateStep.style.display = 'none';
            })
            .catch(error => {
                console.error('Error loading doctors:', error);
                alert('Error loading doctors. Please try again.');
            });
    }

    // Display doctors
    function displayDoctors(doctors) {
        doctorList.innerHTML = '';
        
        if (doctors.length === 0) {
            doctorList.innerHTML = '<p class="empty-state">No doctors available for this specialty.</p>';
            return;
        }

        doctors.forEach(doctor => {
            const doctorCard = document.createElement('div');
            doctorCard.className = 'doctor-card';
            doctorCard.innerHTML = `
                <h4>Dr. ${doctor.user.fullName}</h4>
                <p><strong>Specialty:</strong> ${doctor.specialty}</p>
                <p><strong>Experience:</strong> ${doctor.experience} years</p>
                <p><strong>Qualifications:</strong> ${doctor.qualifications}</p>
                <p><strong>Fee:</strong> ₹${doctor.consultationFee}</p>
                ${doctor.bio ? `<p><small>${doctor.bio}</small></p>` : ''}
                <button type="button" class="btn btn-primary btn-small" onclick="selectDoctor(${doctor.id})">Select</button>
            `;
            doctorList.appendChild(doctorCard);
        });
    }

    // Select doctor (global function)
    window.selectDoctor = function(doctorId) {
        selectedDoctor = doctorId;
        selectedDoctorIdInput.value = doctorId;
        
        // Highlight selected doctor
        document.querySelectorAll('.doctor-card').forEach(card => {
            card.classList.remove('selected');
        });
        event.target.closest('.doctor-card').classList.add('selected');
        
        // Show date selection
        dateStep.style.display = 'block';
        dateStep.scrollIntoView({ behavior: 'smooth' });
    };

    // Handle date selection
    if (appointmentDateInput) {
        appointmentDateInput.addEventListener('change', function() {
            const date = this.value;
            if (date && selectedDoctor) {
                loadAvailableSlots(selectedDoctor, date);
            }
        });
    }

    // Load available time slots
    function loadAvailableSlots(doctorId, date) {
        appointmentTimeSelect.innerHTML = '<option value="">Loading...</option>';
        
        fetch(`/api/doctors/${doctorId}/available-slots?date=${date}`)
            .then(response => response.json())
            .then(slots => {
                appointmentTimeSelect.innerHTML = '';
                
                if (slots.length === 0) {
                    appointmentTimeSelect.innerHTML = '<option value="">No available slots for this date</option>';
                    return;
                }
                
                const defaultOption = document.createElement('option');
                defaultOption.value = '';
                defaultOption.textContent = '-- Select Time Slot --';
                appointmentTimeSelect.appendChild(defaultOption);
                
                slots.forEach(slot => {
                    const option = document.createElement('option');
                    option.value = slot;
                    option.textContent = formatTime(slot);
                    appointmentTimeSelect.appendChild(option);
                });
            })
            .catch(error => {
                console.error('Error loading slots:', error);
                appointmentTimeSelect.innerHTML = '<option value="">Error loading slots</option>';
            });
    }

    // Format time for display
    function formatTime(time) {
        const [hours, minutes] = time.split(':');
        const hour = parseInt(hours);
        const ampm = hour >= 12 ? 'PM' : 'AM';
        const displayHour = hour % 12 || 12;
        return `${displayHour}:${minutes} ${ampm}`;
    }
});

// Auto-hide alerts after 5 seconds
document.addEventListener('DOMContentLoaded', function() {
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        setTimeout(() => {
            alert.style.opacity = '0';
            alert.style.transition = 'opacity 0.5s';
            setTimeout(() => alert.remove(), 500);
        }, 5000);
    });
});
