#!/usr/bin/env bash

    TEST_README="" #$(git log -1 --name-only --pretty=format:'' $new | grep 'readme.md')
    TEST_README_OLD="" #$(git log -1 --name-only --pretty=format:'' $old | grep 'readme.md')
    TEST_MR="" #"asdasd Merge branch Asdasd " #$(echo $issue | grep 'Merge branch')
    git log -1 --name-only --pretty=format:'' $old 
    git log -1 --name-only --pretty=format:'' $new 
    ref="refs/heads/master"
    echo "files $ref $new $old $TEST_README_OLD $TEST_README $TEST_MR" 
        
    if [ -z "$TEST_README" ] && [[ -z "$TEST_README_OLD" && -n "$TEST_MR" ]]; then
      echo "NÃO ALTEROU readme.md" 
      if [ "$ref" == "refs/heads/master" ]; then
        echo 'GL-HOOK-ERR: Commit na master deve alterar o arquivo readme.md' 
        exit 1
      fi
    fi

