<?php
require 'vendor/autoload.php';

use Google\Auth\Credentials\ServiceAccountCredentials;

function getFCMToken() {
    $credentials = new ServiceAccountCredentials(
        'https://www.googleapis.com/auth/firebase.messaging',
        json_decode(file_get_contents('request-manager-rebetonia-33cced0db2ba.json'), true)
    );
    return $credentials->fetchAuthToken()['access_token'];
}

function sendNotification($title, $body) {
    $project_id = 'request-manager-rebetonia';
    $token = getFCMToken();

    $data = [
        'message' => [
            'topic' => 'band',
            'notification' => [
                'title' => $title,
                'body'  => $body
            ],
            'data' => [
                'highlight' => '1'
            ]
        ]
    ];

    $ch = curl_init("https://fcm.googleapis.com/v1/projects/{$project_id}/messages:send");
    curl_setopt($ch, CURLOPT_POST, true);
    curl_setopt($ch, CURLOPT_HTTPHEADER, [
        'Authorization: Bearer ' . $token,
        'Content-Type: application/json'
    ]);
    curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($data));
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    $result = curl_exec($ch);
    curl_close($ch);
    return $result;
}
?>
