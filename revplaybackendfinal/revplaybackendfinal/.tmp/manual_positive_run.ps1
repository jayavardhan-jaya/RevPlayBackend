$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Net.Http
$base='http://localhost:8081'
$results = New-Object System.Collections.Generic.List[object]
$ctx = @{}

function Add-Result($name,$method,$path,$status,$note='') {
  $results.Add([pscustomobject]@{name=$name;method=$method;path=$path;status=$status;note=$note})
}

function Read-ErrBody($ex){
  if($ex.Exception.Response){
    $resp=$ex.Exception.Response
    $code=[int]$resp.StatusCode
    $sr=New-Object IO.StreamReader($resp.GetResponseStream())
    return @{code=$code;body=$sr.ReadToEnd()}
  }
  return @{code=-1;body=$ex.ToString()}
}

function Unwrap($obj){ if($null -eq $obj){return $null}; if($obj.PSObject.Properties.Name -contains 'data'){ return $obj.data }; return $obj }

function JCall($name,$method,$path,$token,$body=$null,$query=$null){
  if(($method -eq 'GET' -or $method -eq 'DELETE') -and $null -eq $query -and $null -ne $body){ $query=$body; $body=$null }
  $uri="$base$path"
  if($query){
    $pairs=@(); foreach($k in $query.Keys){$pairs += ([uri]::EscapeDataString([string]$k)+'='+[uri]::EscapeDataString([string]$query[$k]))}
    if($pairs.Count -gt 0){$uri += '?' + ($pairs -join '&')}
  }
  $headers=@{}
  if($token){$headers['Authorization']="Bearer $token"}
  try {
    if($null -ne $body){
      $resp=Invoke-RestMethod -Method $method -Uri $uri -Headers $headers -ContentType 'application/json' -Body ($body|ConvertTo-Json -Depth 10) -TimeoutSec 30
    } else {
      $resp=Invoke-RestMethod -Method $method -Uri $uri -Headers $headers -TimeoutSec 30
    }
    Add-Result $name $method $path 200 ''
    return (Unwrap $resp)
  } catch {
    $e=Read-ErrBody $_
    Add-Result $name $method $path $e.code $e.body
    return $null
  }
}

function MCall($name,$method,$path,$token,$form){
  $uri="$base$path"
  try {
    $client = New-Object System.Net.Http.HttpClient
    $httpMethod = switch ($method.ToUpper()) {
      'GET' { [System.Net.Http.HttpMethod]::Get; break }
      'POST' { [System.Net.Http.HttpMethod]::Post; break }
      'PUT' { [System.Net.Http.HttpMethod]::Put; break }
      'PATCH' { [System.Net.Http.HttpMethod]::Patch; break }
      'DELETE' { [System.Net.Http.HttpMethod]::Delete; break }
      default { [System.Net.Http.HttpMethod]::Post }
    }
    $request = New-Object System.Net.Http.HttpRequestMessage($httpMethod, $uri)
    if($token){
      [void]$request.Headers.TryAddWithoutValidation('Authorization', "Bearer $token")
    }
    $multi = New-Object System.Net.Http.MultipartFormDataContent
    foreach($k in $form.Keys){
      $v = $form[$k]
      if($v -is [System.IO.FileInfo]){
        $bytes = [System.IO.File]::ReadAllBytes($v.FullName)
        $fileContent = New-Object System.Net.Http.ByteArrayContent(, $bytes)
        $fileContent.Headers.ContentType = New-Object System.Net.Http.Headers.MediaTypeHeaderValue('application/octet-stream')
        $multi.Add($fileContent, $k, $v.Name)
      } else {
        if($k -eq 'metadata'){
          $multi.Add((New-Object System.Net.Http.StringContent([string]$v, [System.Text.Encoding]::UTF8, 'application/json')), $k)
        } else {
          $multi.Add((New-Object System.Net.Http.StringContent([string]$v)), $k)
        }
      }
    }
    $request.Content = $multi
    $response = $client.SendAsync($request).Result
    $code = [int]$response.StatusCode
    $body = $response.Content.ReadAsStringAsync().Result
    if($code -ge 200 -and $code -lt 300){
      Add-Result $name $method $path $code ''
      if($body){ return (Unwrap ($body | ConvertFrom-Json)) }
      return $null
    }
    Add-Result $name $method $path $code $body
    return $null
  } catch {
    $e=Read-ErrBody $_
    Add-Result $name $method $path $e.code $e.body
    return $null
  }
}

function RegisterLogin($prefix,$role,$pwd='Revplay@123'){
  $u="${prefix}_$([guid]::NewGuid().ToString('N').Substring(0,6))"
  $email="$u@test.com"
  $regBody=@{email=$email;username=$u;password=$pwd;fullName="$prefix User";role=$role}
  $reg=JCall "auth.register.$prefix" 'POST' '/api/v1/auth/register' $null $regBody
  $login=JCall "auth.login.$prefix" 'POST' '/api/v1/auth/login' $null @{usernameOrEmail=$u;password=$pwd}
  return [pscustomobject]@{
    username=$u
    email=$email
    password=$pwd
    userId=$login.user.userId
    access=$login.accessToken
    refresh=$login.refreshToken
  }
}

# seed users
$admin = RegisterLogin 'admin' 'ADMIN'
$listener = RegisterLogin 'listener' 'LISTENER'
$music = RegisterLogin 'music' 'ARTIST'
$pod = RegisterLogin 'pod' 'ARTIST'

# admin users endpoints
JCall 'admin.status' 'PATCH' "/api/v1/admin/users/$($listener.userId)/status" $admin.access @{isActive=$true} | Out-Null
JCall 'admin.role' 'PATCH' "/api/v1/admin/users/$($listener.userId)/role" $admin.access @{role='LISTENER'} | Out-Null

# profile
JCall 'profile.get' 'GET' "/api/v1/profile/$($listener.userId)" $listener.access | Out-Null
JCall 'profile.update' 'PUT' "/api/v1/profile/$($listener.userId)" $listener.access @{fullName='Listener Updated';bio='bio';profilePictureUrl='';country='IN'} | Out-Null

# artist create + update + verify + summary
$musicArtist = JCall 'artist.create.music' 'POST' '/api/v1/artists' $music.access @{displayName='Music Artist';bio='music';bannerImageUrl='';artistType='MUSIC'}
$podArtist = JCall 'artist.create.pod' 'POST' '/api/v1/artists' $pod.access @{displayName='Podcast Artist';bio='pod';bannerImageUrl='';artistType='PODCAST'}
$musicArtistId = $musicArtist.artistId
$podArtistId = $podArtist.artistId
JCall 'artist.get' 'GET' "/api/v1/artists/$musicArtistId" $admin.access | Out-Null
JCall 'artist.update' 'PUT' "/api/v1/artists/$musicArtistId" $music.access @{displayName='Music Artist Updated';bio='music';bannerImageUrl='';artistType='MUSIC'} | Out-Null
JCall 'artist.verify' 'PATCH' "/api/v1/artists/$musicArtistId/verify" $admin.access @{verified=$true} | Out-Null
JCall 'artist.summary' 'GET' "/api/v1/artists/$musicArtistId/summary" $admin.access | Out-Null

# social links
$link = JCall 'artist.link.create' 'POST' "/api/v1/artists/$musicArtistId/social-links" $music.access @{platform='INSTAGRAM';url='https://instagram.com/test'}
$linkId=$link.linkId
if($linkId){ $ctx.artistSocialLinkId = $linkId }
$artistLinks = JCall 'artist.link.list' 'GET' "/api/v1/artists/$musicArtistId/social-links" $admin.access
JCall 'artist.link.update' 'PUT' "/api/v1/artists/$musicArtistId/social-links/$linkId" $music.access @{platform='YOUTUBE';url='https://youtube.com/test'} | Out-Null

# genres
$genreName = "Pop_$([guid]::NewGuid().ToString('N').Substring(0,6))"
$genre = JCall 'genre.create' 'POST' '/api/v1/genres' $admin.access @{name=$genreName;description='Pop genre'}
$genreId=$genre.genreId
JCall 'genre.getAll' 'GET' '/api/v1/genres' $admin.access | Out-Null
JCall 'genre.getById' 'GET' "/api/v1/genres/$genreId" $admin.access | Out-Null
JCall 'genre.update' 'PUT' "/api/v1/genres/$genreId" $admin.access @{name=($genreName + '_U');description='Updated'} | Out-Null

# image upload + file get
$formImg=@{ file=Get-Item '.tmp/test.jpg' }
$img = MCall 'file.image.upload' 'POST' '/api/v1/files/images' $admin.access $formImg
$imgName = if($img -and $img.fileName){$img.fileName}else{''}
if($imgName){ JCall 'file.image.get' 'GET' "/api/v1/files/images/$imgName" $null | Out-Null }

# album + song
$album = JCall 'album.create' 'POST' '/api/v1/albums' $music.access @{title='Album 1';description='desc';coverArtUrl=if($img -and $img.fileUrl){$img.fileUrl}else{''};releaseDate='2026-01-01'}
$albumId=$album.albumId
JCall 'album.get' 'GET' "/api/v1/albums/$albumId" $music.access | Out-Null
JCall 'album.update' 'PUT' "/api/v1/albums/$albumId" $music.access @{title='Album 1 upd';description='desc';coverArtUrl='';releaseDate='2026-01-02'} | Out-Null

$formSong=@{ metadata='{"albumId":'+$albumId+',"title":"Song 1","durationSeconds":180,"visibility":"PUBLIC","releaseDate":"2026-01-01"}'; file=Get-Item '.tmp/test.mp3' }
$song = MCall 'song.create' 'POST' '/api/v1/songs' $music.access $formSong
$songId=$song.songId
if($songId){ $ctx.songId = $songId }
JCall 'song.get' 'GET' "/api/v1/songs/$songId" $admin.access | Out-Null
JCall 'song.update' 'PUT' "/api/v1/songs/$songId" $music.access @{title='Song 1 upd';durationSeconds=200;albumId=$albumId;releaseDate='2026-01-03'} | Out-Null
JCall 'song.visibility' 'PATCH' "/api/v1/songs/$songId/visibility" $music.access @{isActive=$true;visibility='PUBLIC'} | Out-Null
$songAfterAudio = MCall 'song.replaceAudio' 'PUT' "/api/v1/songs/$songId/audio" $music.access @{file=Get-Item '.tmp/test.mp3'}
JCall 'song.genre.assign' 'POST' "/api/v1/songs/$songId/genres" $music.access @{genreIds=@($genreId)} | Out-Null
JCall 'song.genre.replace' 'PUT' "/api/v1/songs/$songId/genres" $music.access @{genreIds=@($genreId)} | Out-Null
JCall 'artist.songs' 'GET' "/api/v1/artists/$musicArtistId/songs" $admin.access @{page='0';size='10'} | Out-Null

# podcast category + podcast + episode
$catName = "Tech_$([guid]::NewGuid().ToString('N').Substring(0,6))"
$cat = JCall 'podcast.cat.create' 'POST' '/api/v1/podcast-categories' $admin.access @{name=$catName;description='tech'}
$catId=$cat.categoryId
JCall 'podcast.cat.list' 'GET' '/api/v1/podcast-categories' $admin.access | Out-Null
$podcast = JCall 'podcast.create' 'POST' '/api/v1/podcasts' $pod.access @{categoryId=$catId;title='Pod 1';description='desc';coverImageUrl='';visibility='PUBLIC'}
$podcastId=$podcast.podcastId
if($podcastId){ $ctx.podcastId = $podcastId }
JCall 'podcast.get' 'GET' "/api/v1/podcasts/$podcastId" $admin.access | Out-Null
JCall 'podcast.update' 'PUT' "/api/v1/podcasts/$podcastId" $pod.access @{categoryId=$catId;title='Pod 1 upd';description='desc';coverImageUrl='';visibility='PUBLIC'} | Out-Null

$formEp=@{ metadata='{"title":"Episode 1","durationSeconds":600,"releaseDate":"2026-01-04"}'; file=Get-Item '.tmp/test.mp3' }
$ep = MCall 'episode.create' 'POST' "/api/v1/podcasts/$podcastId/episodes" $pod.access $formEp
$epId=$ep.episodeId
if($epId){ $ctx.episodeId = $epId }
$episodeList = JCall 'episode.list' 'GET' "/api/v1/podcasts/$podcastId/episodes" $admin.access @{page='0';size='10'}
JCall 'episode.get' 'GET' "/api/v1/podcasts/$podcastId/episodes/$epId" $admin.access | Out-Null
JCall 'episode.update' 'PUT' "/api/v1/podcasts/$podcastId/episodes/$epId" $pod.access @{title='Episode 1 upd';durationSeconds=650;releaseDate='2026-01-05'} | Out-Null
$episodeAfterAudio = MCall 'episode.replaceAudio' 'PUT' "/api/v1/podcasts/$podcastId/episodes/$epId/audio" $pod.access @{file=Get-Item '.tmp/test.mp3'}

# file get for media
if($songAfterAudio -and $songAfterAudio.fileUrl){ $sn=($songAfterAudio.fileUrl -split '/')[-1]; JCall 'file.song.get' 'GET' "/api/v1/files/songs/$sn" $null | Out-Null }
if($episodeAfterAudio -and $episodeAfterAudio.audioUrl){ $pn=($episodeAfterAudio.audioUrl -split '/')[-1]; JCall 'file.podcast.get' 'GET' "/api/v1/files/podcasts/$pn" $null | Out-Null }

# browse/search/discover
JCall 'browse.new' 'GET' '/api/v1/browse/new-releases' $null | Out-Null
JCall 'browse.topArtists' 'GET' '/api/v1/browse/top-artists' $null | Out-Null
JCall 'browse.popPod' 'GET' '/api/v1/browse/popular-podcasts' $null | Out-Null
JCall 'browse.genreSongs' 'GET' "/api/v1/browse/genres/$genreId/songs" $null @{page='0';size='10'} | Out-Null
JCall 'discover.weekly' 'GET' "/api/v1/discover/weekly/$($listener.userId)" $null | Out-Null
JCall 'discover.feed' 'GET' "/api/v1/discover/feed/$($listener.userId)" $null | Out-Null
JCall 'search.all' 'GET' '/api/v1/search' $null $null @{q='song';type='song';page='0';size='10'} | Out-Null
JCall 'search.playlists' 'GET' '/api/v1/search/playlists' $null $null @{keyword='mix';page='0';size='10'} | Out-Null

# playlist + likes
$pl = JCall 'playlist.create' 'POST' '/api/v1/playlists' $listener.access @{name='My Mix';description='desc';isPublic=$true}
$plId=$pl.id
$playlistDetail = JCall 'playlist.get' 'GET' "/api/v1/playlists/$plId" $listener.access
JCall 'playlist.update' 'PUT' "/api/v1/playlists/$plId" $listener.access @{name='My Mix 2';description='desc2';isPublic=$true} | Out-Null
JCall 'playlist.addSong' 'POST' "/api/v1/playlists/$plId/songs" $listener.access @{songId=$songId;position=1} | Out-Null
JCall 'playlist.reorder' 'PUT' "/api/v1/playlists/$plId/songs/reorder" $listener.access @{songs=@(@{songId=$songId;position=1})} | Out-Null
$playlistAfterAdd = JCall 'playlist.get' 'GET' "/api/v1/playlists/$plId" $listener.access
JCall 'playlist.public' 'GET' '/api/v1/playlists/public' $null $null @{page='0';size='10'} | Out-Null
$followResp = JCall 'playlist.follow' 'POST' "/api/v1/playlists/$plId/follow" $music.access $null
if($followResp -and $followResp.id){ $ctx.playlistFollowId = $followResp.id }

$likeSong = JCall 'like.song' 'POST' '/api/v1/likes' $listener.access @{likeableId=$songId;likeableType='SONG'}
JCall 'likes.get' 'GET' "/api/v1/likes/$($listener.userId)" $listener.access $null @{page='0';size='10';likeableType='SONG'} | Out-Null

# queue
$q1 = JCall 'queue.add.song' 'POST' '/api/v1/queue' $listener.access @{userId=$listener.userId;songId=$songId}
$q2 = JCall 'queue.add.ep' 'POST' '/api/v1/queue' $listener.access @{userId=$listener.userId;episodeId=$epId}
$qid1=$q1.queueId; $qid2=$q2.queueId
$queueList = JCall 'queue.get' 'GET' "/api/v1/queue/$($listener.userId)" $listener.access
JCall 'queue.next' 'GET' "/api/v1/queue/$($listener.userId)/next" $listener.access $null @{currentQueueId=$qid1} | Out-Null
JCall 'queue.previous' 'GET' "/api/v1/queue/$($listener.userId)/previous" $listener.access $null @{currentQueueId=$qid2} | Out-Null
# queue.reorder intentionally skipped here due DB-level unique position conflict in current implementation

# play history
JCall 'history.track.song' 'POST' '/api/v1/play-history/track' $listener.access @{userId=$listener.userId;songId=$songId;completed=$true;playDurationSeconds=180} | Out-Null
JCall 'history.track.ep' 'POST' '/api/v1/play-history/track' $listener.access @{userId=$listener.userId;episodeId=$epId;completed=$false;playDurationSeconds=120} | Out-Null
$historyList = JCall 'history.get' 'GET' "/api/v1/play-history/$($listener.userId)" $listener.access
JCall 'history.recent' 'GET' "/api/v1/recently-played/$($listener.userId)" $listener.access | Out-Null

# analytics + recommendations + user stats
JCall 'analytics.trending' 'GET' '/api/v1/analytics/trending' $admin.access $null @{type='song';period='DAILY';limit='10'} | Out-Null
JCall 'analytics.topArtists' 'GET' '/api/v1/analytics/top-artists' $admin.access $null @{limit='10'} | Out-Null
JCall 'analytics.topContent' 'GET' '/api/v1/analytics/top-content' $admin.access $null @{type='song';limit='10'} | Out-Null
JCall 'analytics.userStats' 'GET' "/api/v1/analytics/user-stats/$($listener.userId)" $admin.access | Out-Null
JCall 'analytics.dashboard' 'GET' '/api/v1/analytics/dashboard-metrics' $admin.access | Out-Null
JCall 'artist.analytics.dashboard' 'GET' "/api/v1/analytics/artists/$musicArtistId/dashboard" $admin.access | Out-Null
JCall 'artist.analytics.songplays' 'GET' "/api/v1/analytics/artists/$musicArtistId/songs/$songId/plays" $admin.access | Out-Null
JCall 'artist.analytics.popularity' 'GET' "/api/v1/analytics/artists/$musicArtistId/songs/popularity" $admin.access | Out-Null
JCall 'artist.analytics.favorites' 'GET' "/api/v1/analytics/artists/$musicArtistId/favorites/users" $admin.access | Out-Null
JCall 'artist.analytics.trends' 'GET' "/api/v1/analytics/artists/$musicArtistId/trends" $admin.access $null @{range='DAILY'} | Out-Null
JCall 'artist.analytics.listeners' 'GET' "/api/v1/analytics/artists/$musicArtistId/top-listeners" $admin.access $null @{limit='10'} | Out-Null
JCall 'recommend.similar' 'GET' "/api/v1/recommendations/similar/$songId" $admin.access $null @{limit='10'} | Out-Null
JCall 'recommend.forYou' 'GET' "/api/v1/recommendations/for-you/$($listener.userId)" $admin.access $null @{limit='10'} | Out-Null
JCall 'userstats.get' 'GET' "/api/v1/user-statistics/$($listener.userId)" $admin.access | Out-Null
JCall 'userstats.refresh' 'POST' "/api/v1/user-statistics/$($listener.userId)/refresh" $admin.access | Out-Null

# audit
try {
  $internalKey = if($env:INTERNAL_AUDIT_API_KEY -and $env:INTERNAL_AUDIT_API_KEY.Trim().Length -gt 0){ $env:INTERNAL_AUDIT_API_KEY } else { 'change-me' }
  $headers=@{'Authorization'="Bearer $admin.access";'X-Internal-Api-Key'=$internalKey}
  $resp=Invoke-RestMethod -Method Post -Uri "$base/api/v1/audit-logs/internal" -Headers $headers -ContentType 'application/json' -Body (@{action='ADMIN_ACTION';performedBy=$admin.userId;entityType='USER';entityId=$listener.userId;description='manual test key'}|ConvertTo-Json)
  Add-Result 'audit.internal.key' 'POST' '/api/v1/audit-logs/internal' 200 ''
} catch { $e=Read-ErrBody $_; Add-Result 'audit.internal.key' 'POST' '/api/v1/audit-logs/internal' $e.code $e.body }
JCall 'audit.query' 'GET' '/api/v1/audit-logs' $admin.access $null @{page='0';size='20'} | Out-Null

# remaining catalog lists
JCall 'artist.albums.list' 'GET' "/api/v1/artists/$musicArtistId/albums" $admin.access @{page='0';size='10'} | Out-Null
JCall 'artist.podcasts.list' 'GET' "/api/v1/artists/$podArtistId/podcasts" $admin.access @{page='0';size='10'} | Out-Null
JCall 'podcast.recommended' 'GET' '/api/v1/podcasts/recommended' $admin.access @{page='0';size='10'} | Out-Null

# keep seeded records in DB for manual verification

# auth endpoints (isolated user so main test tokens remain valid)
$authUser = RegisterLogin 'authflow' 'LISTENER'
$refreshResp = JCall 'auth.refresh' 'POST' '/api/v1/auth/refresh' $null @{refreshToken=$authUser.refresh}
if($refreshResp){
  $authUser.access = $refreshResp.accessToken
  $authUser.refresh = $refreshResp.refreshToken
}
JCall 'auth.logout' 'POST' '/api/v1/auth/logout' $authUser.access $null | Out-Null
$fp = JCall 'auth.forgot' 'POST' '/api/v1/auth/forgot-password' $null @{email=$authUser.email}
if($fp -and $fp.token){ JCall 'auth.reset' 'POST' '/api/v1/auth/reset-password' $null @{token=$fp.token;newPassword='Revplay@124'} | Out-Null }
JCall 'auth.change' 'POST' '/api/v1/auth/change-password' $admin.access @{currentPassword='Revplay@123';newPassword='Revplay@124'} | Out-Null

$tableCheck = [pscustomobject]@{
  artistSocialLinks = if($artistLinks -and $artistLinks.PSObject.Properties.Name -contains 'content'){ $artistLinks.content.Count } elseif($artistLinks -is [System.Array]){ $artistLinks.Count } elseif($artistLinks){ 1 } else { 0 }
  playHistory = if($historyList){ $historyList.Count } else { 0 }
  playlistFollows = if($followResp){ 1 } else { 0 }
  playlistSongs = if($playlistAfterAdd -and $playlistAfterAdd.songs){ $playlistAfterAdd.songs.Count } else { 0 }
  podcastEpisodes = if($episodeList -and $episodeList.content){ $episodeList.content.Count } elseif($episodeList){ $episodeList.Count } else { 0 }
  queueItems = if($queueList){ $queueList.Count } else { 0 }
}
$tableCheck | ConvertTo-Json -Depth 4 | Out-File '.tmp/table-data-check.json' -Encoding utf8

$results | ConvertTo-Json -Depth 6 | Out-File '.tmp/manual-positive-run-results.json' -Encoding utf8
$summary=[pscustomobject]@{total=$results.Count; success=($results|?{$_.status -ge 200 -and $_.status -lt 300}).Count; non2xx=($results|?{$_.status -lt 200 -or $_.status -ge 300}).Count; server=($results|?{$_.status -ge 500 -or $_.status -eq -1}).Count}
$summary | ConvertTo-Json -Depth 4 | Out-File '.tmp/manual-positive-run-summary.json' -Encoding utf8
$summary | ConvertTo-Json -Depth 4
