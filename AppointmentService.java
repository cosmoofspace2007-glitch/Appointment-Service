package m3.appointmentservice;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final RestTemplate restTemplate;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            RestTemplate restTemplate) {

        this.appointmentRepository = appointmentRepository;
        this.restTemplate = restTemplate;
    }

    public Appointment createAppointment(
            AppointmentRequest request) {

        PatientResponse patient =
                restTemplate.getForObject(
                        "http://PATIENT-SERVICE/api/v1/patients/"
                                + request.getPatientId(),
                        PatientResponse.class);

        if (patient == null) {
            throw new RuntimeException(
                    "Patient does not exist");
        }

        DoctorResponse doctor =
                restTemplate.getForObject(
                        "http://DOCTOR-SERVICE/api/v1/doctors/"
                                + request.getDoctorId(),
                        DoctorResponse.class);

        if (doctor == null) {
            throw new RuntimeException(
                    "Doctor does not exist");
        }

        Appointment appointment =
                Appointment.builder()
                        .patientId(request.getPatientId())
                        .doctorId(request.getDoctorId())
                        .appointmentDate(
                                request.getAppointmentDate())
                        .reason(request.getReason())
                        .status(request.getStatus())
                        .build();

        return appointmentRepository.save(
                appointment);
    }
}