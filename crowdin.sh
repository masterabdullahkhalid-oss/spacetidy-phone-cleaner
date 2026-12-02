#!/bin/sh
export CROWDIN_PERSONAL_TOKEN=`cat ~/.config/projects/com.kmtech.spacetidy/crowdin.key`
alias crowdin-cli='java -jar crowdin-cli.jar'
crowdin-cli "$@"
