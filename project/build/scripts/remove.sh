#!/bin/bash
# AUTHOR: mattF11
# DESCRIPTION: script used to remove installed packages and project directory
####################################################################################
# DIRECTORY LIST
a="$HOME"
b="$HOME/dnglab"
c="$HOME/dnglab/target/release"
d="$HOME/dnglab-gui"
#TMPDIR="/tmp"
#TMPFILE="dnglab_install-scriptREAD.txt"
#####################################################################################
# set -euo pipefail = -e stop script if command fails, -u uninitialized variabile error, -o pipefail if pipeline fails,script fails
# fix the dependancies skipped,it works well but now is placed inside the directory check,which isn't the right thing for it
set -euo pipefail

# 1.0 available options
#echo "Selected: Install dnglab"
cd "$a" || { echo "ERROR: cannot cd into $a"; exit 1; }

####################################################################################
#DEPENDANCIES(openSUSE tumbleweed/leap,debian,fedora)
#openSUSE
function openSUSE_function
{  
    if [[ "${EUID:-$(id -u)}" -ne 0 ]]
    then
	SUDO=(sudo)
    else
	SUDO=()
    fi

    ZYPPER_PACKAGES=(
	rust
	cargo
    )
    #remove project dir
    rm -rf "$b"
    "${SUDO[@]}" zypper --non-interactive rm "${ZYPPER_PACKAGES[@]}"
    return 0
}

#special opensuse function for immutable Micro variants
function openSUSE-Micro_function
{  
    if [[ "${EUID:-$(id -u)}" -ne 0 ]]
    then
	SUDO=(sudo)
    else
	SUDO=()
    fi

    ZYPPER_PACKAGES=(
	rust
	cargo
    )
    #transactional-update has the same syntax as non-interactive mode from zypper
    #remove project dir
    rm -rf "$b"
    "${SUDO[@]}" transactional-update pkg rm --non-interactive "${ZYPPER_PACKAGES[@]}"
    return 0
}


#fedora
function fedora_function
{
    if [[ "${EUID:-$(id -u)}" -ne 0 ]]
    then
	SUDO=(sudo)
    else
	SUDO=()
    fi

    DNF_PACKAGES=(
	rust
	cargo
    )
     #remove project dir
    rm -rf "$b"
    "${SUDO[@]}" dnf remove -y "${DNF_PACKAGES[@]}"
    return 0
}


#debian
function debian_function
{
    if [[ "${EUID:-$(id -u)}" -ne 0 ]]
    then
	SUDO=(sudo)
    else
	SUDO=()
    fi

    APT_PACKAGES=(
	#rust
	cargo
    )
     #remove project dir
    rm -rf "$b"
    "${SUDO[@]}" apt remove -y "${APT_PACKAGES[@]}" && "${SUDO[@]}" apt autoremove -y "${APT_PACKAGES[@]}"
    return 0
}


#ubuntu
function ubuntu_function
{
    if [[ "${EUID:-$(id -u)}" -ne 0 ]]
    then
	SUDO=(sudo)
    else
	SUDO=()
    fi

    APT_PACKAGES=(
	#rust
	cargo
    )
     #remove project dir
    rm -rf "$b"
    "${SUDO[@]}" apt remove -y "${APT_PACKAGES[@]}" && "${SUDO[@]}" apt autoremove -y "${APT_PACKAGES[@]}"
    return 0
}
########################################################################################


########################################################################################
# DISTRO NAME
#source /etc/os-release
#distro="$ID"
#searching the distro name: grep distro id from /etc/os-relase,then cut
#distro=$(grep '^ID=' /etc/os-release | cut -d= -f2 | tr -d '""')
# distro and ID
distro=$(grep '^ID=' /etc/os-release | cut -d= -f2 | tr -d '"')
#adding transactional flavours
transactional=$(grep '^VARIANT=' /etc/os-release | cut -d= -f2 | tr -d '"')
ID="$distro"
VARIANT="$transactional"

# a case should make adding the immutable distros simpler,a function for them as well.
case "$ID" in
    openSUSE-tumbleweed|opensuse-tumbleweed|openSUSE-leap|opensuse-leap)
	echo "openSUSE Tumbleweed/Leap detected"
	#exec openSUSE tumbleweed/leap  function
	#checking if the distro is transactional or not
	openSUSE_function
	exit 0
	;;


    #openSUSE Leap 16.1 immutable variant(ex Leap Micro and still Leap
    #Micro unti EOL)
    Micro)
	echo "Micro detected"
	#exec openSUSE tumbleweed/leap  function
	#checking if the distro is transactional or not
	openSUSE-Micro_function
	exit 0
	;;


    fedora|Fedora)
	echo "Fedora detected"
	#exec Fedora function
	fedora_function
	exit 0
	;;

    debian|Debian)
	echo "Debian detected"
	#exec Debian function
	debian_function
	exit 0
	;;

    ubuntu|Ubuntu)
	echo "Ubuntu detected"
	#exec Ubuntu function
	ubuntu_function
	exit 0
	;;

    #if none of them
    *)
	echo "Unsupported distro: $distro"
	exit 1
	;;
esac
;;
###############################################################################################


