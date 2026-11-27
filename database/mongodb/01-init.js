db = db.getSiblingDB("smart_clinic");

db.createCollection("prescriptions");

db.prescriptions.createIndex({ patientId: 1 });
db.prescriptions.createIndex({ doctorId: 1 });
db.prescriptions.createIndex({ appointmentId: 1 });

db.prescriptions.insertOne({
    appointmentId: 1,
    patientId: 1,
    doctorId: 1,
    patientName: "John Smith",
    medications: [
        {
            name: "Demo medication",
            dosage: "Demo dosage",
            duration: "Demo duration"
        }
    ],
    doctorNotes: "Educational test record",
    createdAt: new Date()
});
