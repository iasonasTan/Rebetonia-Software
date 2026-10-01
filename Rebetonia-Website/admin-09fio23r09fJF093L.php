<?php
header('Content-Type: text/html; charset=utf-8');
function done() {
    header("Location: {$_SERVER['REQUEST_URI']}");
    exit;
}
    
$pdo = new PDO(
    "mysql:host=sql308.infinityfree.com;dbname=if0_41623449_req",
    "if0_41623449",
    "31215181iqAI"
);
$pdo->exec("SET NAMES 'utf8mb4'");
$pdo->query("DELETE FROM Reqs WHERE trashed = 1 AND trashed_at < NOW() - INTERVAL 15 DAY");
$last_insert_id = $pdo->query("SELECT MAX(id) FROM Reqs")->fetchColumn();

if ($_POST['clear_trash'] ?? false) {
    $stmt = $pdo->query("DELETE FROM Reqs WHERE Reqs.trashed = 1");
    done();
}
if ($_POST['mark_important'] ?? false) {
    $stmt = $pdo->prepare("UPDATE Reqs SET important = 1 WHERE id = ?");
    $stmt-> execute([$_POST['mark_important']]);
    done();
}
if ($_POST['mark_not_important'] ?? false) {
    $stmt = $pdo->prepare("UPDATE Reqs SET important = 0 WHERE id = ?");
    $stmt-> execute([$_POST['mark_not_important']]);
    done();
}
if ($_POST['restore_id'] ?? false) {
    $stmt = $pdo->prepare("UPDATE Reqs SET trashed = 0 WHERE id = ?");
    $stmt-> execute([$_POST['restore_id']]);
    done();
}
if ($_POST['delete_id'] ?? false) {
    $stmt = $pdo->prepare("UPDATE Reqs SET trashed = 1, trashed_at = NOW() WHERE id = ?");
    $stmt-> execute([$_POST['delete_id']]);
    done();
}
$results = $pdo->query("SELECT * FROM Reqs ORDER BY Reqs.id DESC")->fetchAll(PDO::FETCH_ASSOC);
function minToSec($mins) : string {
    $hours = 0;
    while($mins >= 60) {
        $mins -= 60;
        $hours += 1;
    }
    return "{$hours} hours and {$mins} minutes";
}

// Checks if magic constant with given name exists in $_GET
function propertyExists($name) {
    return $_GET[$name] ?? false;
}

// Checks if maic constants with given names exist in $_GET
// Uses #propertyExists()
function propertiesExist($names) {
    foreach ($names as $name) {
        if(!propertyExists($name)) {
            return false;
        }
    }
    return true;
}

define("USE_DEFAULT_STYLE", !propertiesExist(array('bc', 'fc', 'br', 'p', 'm', 'fw', 'bw')));

function listReqs($results, $trashed, $important, $last_insert_id, $highlight) {
     foreach($results as $row) {
        if($row['trashed'] == $trashed && $row['important'] == $important) {
            if($highlight == 1 && $row['id'] != $last_insert_id) {
                continue;
            }
            
            $id      = $row['id'];
            $contact = $row['contact'];
            $euros   = $row['euros'];
            $minutes = minToSec($row['minutes']);
            $info    = $row['info'];

            $delete_button_text   = $trashed == 0 ? "Delete"    : "Restore";
            $delete_button_action = $trashed == 0 ? "delete_id" : "restore_id";
            $delete_button_class  = $trashed == 0 ? "rb-delete" : "rb-restore";

            $important_button_text   = $important == 0 ? "Mark as important"  : "Unmark as important";
            $important_button_action = $important == 0 ? "mark_important"     : "mark_not_important";
            $important_button_class  = $important == 0 ? "mark_important"     : "mark_not_important";
            
            $important_button = $trashed == 0 ? "
            		<form method='POST'>
                        <input type='hidden' name='{$important_button_action}' value='{$id}'>
                        <button class='{$important_button_class}' type='submit'>{$important_button_text}</button>
                    </form>" : "";

            $request_style = ($last_insert_id == $row['id'] && $highlight == 1 && USE_DEFAULT_STYLE) ? "background: orange;" : "";
            echo <<<HTML
            <div class="request" style="{$request_style}">
                <div class="info_div">
                    Στοιχεία επικοινωνίας: {$contact}<br>
                    Αμοιβή: {$euros}€<br>
                    Χρόνος: {$minutes}<br>
                    Επιπλέον πληροφορίες: {$info}<br>
                </div>
                <div class="buttons_div">
                	<form method='POST'>
                        <input type='hidden' name='{$delete_button_action}' value='{$id}'>
                        <button class='{$delete_button_class}' type='submit'>{$delete_button_text}</button>
                    </form>
                    {$important_button}
                </div>
            </div>
            HTML;
        }
    }
}
?>
<!DOCTYPE html>
<html lang="el">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
    <meta charset="UTF-8">
    
    <?php
    	
    	// If ALL properties are defined, load them as style and don't load default style.
    	// If even one property doesn't exist, load ONLY default style.
        if(!USE_DEFAULT_STYLE) {
			echo "
            <style>
			body, button, .request {
				background: #{$_GET['bc']};
                color: #{$_GET['fc']};
                border-radius: {$_GET['br']}px;
                border: {$_GET['bw']}px solid #{$_GET['fc']};
                padding: {$_GET['p']}px;
                margin: {$_GET['m']}px;
                font-weight: {$_GET['fw']};
			}
            .section-title {
            	margin-bottom: 2px;
            }
            </style>
            ";
        } else {
            echo "<link rel=\"stylesheet\" href=\"./css/admin-style.css\">";
        }
    ?>
</head>
<body>
    <?php
    	if(($_GET['night'] ?? false) && $_GET['night'] == 1 && USE_DEFAULT_STYLE) {
            echo "<script>
                    document.body.classList.remove(\"day\");
                    document.body.classList.add(\"night\");
                </script>";
        }
    ?>
    
    <?php
    	if($_GET['highlight'] ?? false && $_GET['highlight'] == 1) {
            echo "<p class=\"section-title\">NEW:</p>";
            listReqs($results, 0, 1, $last_insert_id, 1);
            listReqs($results, 0, 0, $last_insert_id, 1);
        }
    ?>
    
    <p class="section-title">IMPORTANT:</p>
    <?php listReqs($results, 0, 1, $last_insert_id, 0); ?>
    
    <p class="section-title">OTHERS:</p>
    <?php listReqs($results, 0, 0, $last_insert_id, 0); ?>
    
    <div style="display: flex; flex-direction: row; align-items: center; justify-content: space-between;">
    <p class="section-title">TRASHED:</p>
    <form method="POST" onsubmit="return confirm('Are you sure you want to clear the trash? This cannot be undone.');">
        <button style="height: max-content; margin-right: 5px;" class="rb-delete" type="submit">Clear Trash</button>
        <input type='hidden' name='clear_trash' value='1'>
    </form>
</div>
    <?php listReqs($results, 1, 1, $last_insert_id, 0); ?>
    <?php listReqs($results, 1, 0, $last_insert_id, 0); ?>
    
    <script>
        document.querySelectorAll("form").forEach(form => {
            form.addEventListener("submit", () => {
                sessionStorage.setItem("scrollY", window.scrollY);
            });
        });
        window.addEventListener("load", () => {
            const scrollY = sessionStorage.getItem("scrollY");
            if (scrollY) {
                window.scrollTo(0, parseInt(scrollY));
                sessionStorage.removeItem("scrollY");
            }
        });
    </script>
</body>
</html>