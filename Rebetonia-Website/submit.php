<?php
// 1. Σύνδεση με σωστό Encoding
try {
    $pdo = new PDO("mysql:host=sql308.infinityfree.com;dbname=if0_41623449_req", "if0_41623449", "31215181iqAI");
    $pdo->exec("SET NAMES 'utf8mb4'");
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
} catch (PDOException $e) {
    die("Error: " . $e->getMessage());
}

// 2. Έλεγχος αν στάλθηκαν δεδομένα (Basic Validation)
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    
    $contact = $_POST['contact'] ?? '';
    $euros   = $_POST['euros'] ?? 0;
    $minutes = $_POST['minutes'] ?? 0;
    $info    = $_POST['info'] ?? '';

    // 3. Εισαγωγή στη βάση
    $stmt = $pdo->prepare("INSERT INTO Reqs (contact, euros, minutes, info) VALUES (?, ?, ?, ?)");
    $stmt->execute([$contact, $euros, $minutes, $info]);

    // 4. Ειδοποίηση
    // Βεβαιώσου ότι το notify.php δεν κάνει echo τίποτα!
    require_once 'notify.php';
    sendNotification("Νέο αίτημα!", "Από: " . $contact);

    // 5. Ανακατεύθυνση
    header("Location: success.html");
    exit; // Πάντα βάζουμε exit μετά από header redirect
} else {
    // Αν κάποιος πάει να το ανοίξει απευθείας χωρίς POST
    header("Location: index.html");
    exit;
}
?>