#!/usr/bin/env just --justfile
set dotenv-load
set windows-shell := ["powershell.exe", "-c"]

shebang := if os_family() == "windows" { "powershell.exe" } else { "/usr/bin/env sh" }

project_root := env("JML_PROJECT_ROOT", justfile_directory())
version_root := env("JML_OUTPUT_ROOT", "./versionen")


[private]
default:
    @just --list --unsorted

init: install build

[unix]
install:
	#!/usr/bin/env sh
	if ! command -v jml >/dev/null 2>&1
	then
		if command -v uv >/dev/null 2>&1; then
			echo "Installing jml using uv.."
			uv tool install jml
		elif [ command -v pipx >/dev/null 2>&1 ]; then
			echo "Installing jml using pipx.."
			pipx install jml
		else
			echo "Installing jml using pip3.."
			pip3 install jml
		fi
	fi

[windows]
install:
	#!powershell.exe
	if (-not (Get-Command jml -ErrorAction SilentlyContinue)) {
		if (Get-Command uv -ErrorAction SilentlyContinue) {
				Write-Host "Installing jml using uv.."
				uv tool install jml
		}
		elseif (Get-Command pipx -ErrorAction SilentlyContinue) {
				Write-Host "Installing jml using pipx.."
				pipx install jml
		}
		else {
				Write-Host "Installing jml using pip3.."
				pip3 install jml
		}
	}

[unix]
build:
	#!/usr/bin/env sh
	find . -name 'jml.toml' \! -path "*/out/*" \! -path "./jml.toml" -type f | while read -r p; do
		d=$(dirname "$p")
		just ml "$d"
	done

[windows]
build:
	#!powershell.exe
	Get-ChildItem -Path . -Recurse -Filter "jml.toml" -File |
		Where-Object {
			$_.FullName -notlike "*\out\*" -and
			$_.FullName -ne (Join-Path $PWD "jml.toml")
		} |
		ForEach-Object {
			$directory = $_.DirectoryName
			just ml $directory
		}

ml project *args:
	jml --project-root "{{project_root}}" --output-dir "{{version_root}}" "{{project}}" {{args}}
