<?php define('LATEST_VERSION', "5.0"); ?>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="./admin-style.css">
    <style>
        #parent { align-items: left; }
        p, a { font-size: 1.2rem; }
        body.day { background: white; }
        body.day p, body.day a { color: black; }
        body.night { background: #2f2f2f; }
        body.night p, body.night a { color: white; }
    </style>
</head>
<body>
    <?php
    	if($_GET['night'] ?? false) {
            if($_GET['night'] == 1) {
                echo "<script>
                        document.body.classList.remove(\"day\");
                        document.body.classList.add(\"night\");
                      </script>";
            }
            if($_GET['night'] == 0) {
                echo "<script>
                        document.body.classList.remove(\"night\");
                        document.body.classList.add(\"day\");
                      </script>";
            }
        }
    ?>
    
    <div style="display: flex; flex-direction: column;" id="parent">
        <?php
            if ($_GET['version'] ?? false) {
                if($_GET['version'] < LATEST_VERSION) {
                    echo "<p>Update available!</p>";
                    echo "<a href=\"./application_supplier.html\">Download the latest version</a>";
                } else {
                    echo "<p>You're up to date!</p>";
                }
                echo "<p>Latest version: " . LATEST_VERSION . "</p>";
            }
        ?>
    </div>
</body>
</html>